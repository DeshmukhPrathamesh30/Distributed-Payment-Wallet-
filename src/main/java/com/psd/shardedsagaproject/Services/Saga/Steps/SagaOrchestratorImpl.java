package com.psd.shardedsagaproject.Services.Saga.Steps;

import com.psd.shardedsagaproject.Entities.SagaInstance;
import com.psd.shardedsagaproject.Entities.SagaStatus;
import com.psd.shardedsagaproject.Entities.SagaStep;
import com.psd.shardedsagaproject.Entities.StepStatus;
import com.psd.shardedsagaproject.Repositories.SagaInstanceRepository;
import com.psd.shardedsagaproject.Repositories.SagaStepRepository;
import com.psd.shardedsagaproject.Services.Saga.SagaContext;
import com.psd.shardedsagaproject.Services.Saga.SagaStepInterface;
import jakarta.transaction.Transactional;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SagaOrchestratorImpl implements SagaOrchestrator{

    private final ObjectMapper objectMapper;
    private final SagaInstanceRepository sagaInstanceRepository;
    private final SagaStepRepository sagaStepRepository;
    private final SagaStepFactory sagaStepFactory;

    @Override
    @Transactional
    public Long startSaga(SagaContext context) {
        try {
            String contextJson = objectMapper.writeValueAsString(context);
            SagaInstance sagaInstance = SagaInstance
                    .builder()
                    .context(contextJson)
                    .status(SagaStatus.STARTED)
                    .build();

            sagaInstance = sagaInstanceRepository.save(sagaInstance);

            log.info("Started saga with Id{}", sagaInstance.getId());

            return  sagaInstance.getId();

        }catch (Exception e) {
            log.error("Error while starting saga ", e);
            throw new RuntimeException("Error while starting saga", e);
        }
    }

    @Override
    @Transactional
    public boolean executeStep(Long sagaInstanceId, String stepName) {

        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(() -> new RuntimeException("Saga Instance not found"));

        SagaStepInterface step = sagaStepFactory.getSagaStep(stepName);
        if(step == null)
        {
            log.error("Saga Step Not Found for stepname {}", stepName);
            throw new RuntimeException("Saga Step Not Found");
        }

        SagaStep sagaStepDB = sagaStepRepository.findBySagaInstanceIdAndStatus(sagaInstanceId,StepStatus.PENDING)
                .stream()
                .filter(s-> s.getStepName().equals(stepName))
                .findFirst()
                .orElse(SagaStep.builder().sagaInstanceId(sagaInstanceId).stepName(stepName).status(StepStatus.PENDING).build());

        if(sagaStepDB.getId() == null)
        {
            sagaStepDB = sagaStepRepository.save(sagaStepDB);
        }

        try{
            SagaContext sagaContext = objectMapper.readValue(sagaInstance.getContext(),SagaContext.class);

            sagaStepDB.markAsRunning();
            sagaStepRepository.save(sagaStepDB);
            boolean success = step.execute(sagaContext);

            if(success)
            {
                sagaStepDB.markAsCompeleted();
                sagaStepRepository.save(sagaStepDB);

                sagaInstance.setCurrentStep(stepName);
                sagaInstance.setStatus(SagaStatus.RUNNING);
                sagaInstanceRepository.save(sagaInstance);

                log.info("Step {} executed Successfully ", stepName);
                return true;
            }
            else {

                sagaStepDB.markAsFailed();
                sagaStepRepository.save(sagaStepDB);
                log.info("Step {} Failed ", stepName);
                return false;
            }

        }catch (Exception e)
        {
            sagaStepDB.markAsFailed();
            sagaStepRepository.save(sagaStepDB);
            log.info("Step {} Failed ", stepName);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean compensateStep(Long sagaInstanceId, String stepName) {

        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(() -> new RuntimeException("Saga Instance not found"));

        SagaStepInterface step = sagaStepFactory.getSagaStep(stepName);
        if(step == null)
        {
            log.error("Saga Step Not Found for stepname {}", stepName);
            throw new RuntimeException("Saga Step Not Found");
        }

        SagaStep sagaStepDB = sagaStepRepository.findBySagaInstanceIdAndStepNameAndStatus(sagaInstanceId,stepName,StepStatus.COMPLETED)
                .orElse(null);

        if(sagaStepDB.getId() == null) {
            return true;
        }

        try{
            SagaContext sagaContext = objectMapper.readValue(sagaInstance.getContext(),SagaContext.class);

            sagaStepDB.markAsCompensating();
            sagaStepRepository.save(sagaStepDB);
            boolean success = step.compensate(sagaContext);

            if(success)
            {
                sagaStepDB.markAsCompensated();
                sagaStepRepository.save(sagaStepDB);

                log.info("Step {} Compensated Successfully ", stepName);
                return true;
            }
            else {

                sagaStepDB.markAsFailed();
                sagaStepRepository.save(sagaStepDB);
                log.info("Step {} Failed ", stepName);
                return false;
            }

        }catch (Exception e)
        {
            sagaStepDB.markAsFailed();;
            sagaStepRepository.save(sagaStepDB);
            log.info("Step {} Failed ", stepName);
            return false;
        }
    }

    @Override
    @Transactional
    public SagaInstance getSagaInstance(Long sagaInstanceId) {
        return sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow( ()-> new RuntimeException("Saga Instance Not Found"));
    }

    @Override
    @Transactional
    public void compensateSaga(Long sagaInstanceId) {
        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(()-> new  RuntimeException("Saga Instance Not Found"));

        sagaInstance.setStatus(SagaStatus.COMPENSATING);
        sagaInstanceRepository.save(sagaInstance);

        List<SagaStep> completedSteps = sagaStepRepository.findCompletedStepsBySagaInstanceId(sagaInstanceId);

        boolean allCompensated = true;

        for(SagaStep completedStep : completedSteps)
        {
            boolean compensated = this.compensateStep(sagaInstanceId,completedStep.getStepName());

            if (!compensated)
            {
                allCompensated = false;
            }

            if(allCompensated)
            {
                sagaInstance.setStatus(SagaStatus.COMPENSATED);
                sagaInstanceRepository.save(sagaInstance);
                log.info("saga {} compensated successfully ",sagaInstance);
            }else {
                log.info("saga {} compensation failed ",sagaInstance);

            }
        }
    }

    @Override
    @Transactional
    public void failSaga(Long sagaInstanceId) {
        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(()-> new  RuntimeException("Saga Instance Not Found"));

        sagaInstance.setStatus(SagaStatus.FAILED);
        sagaInstanceRepository.save(sagaInstance);
    }

    @Override
    @Transactional
    public void completeSaga(Long sagaInstanceId) {
        SagaInstance sagaInstance = sagaInstanceRepository.findById(sagaInstanceId)
                .orElseThrow(()-> new  RuntimeException("Saga Instance Not Found"));

        sagaInstance.setStatus(SagaStatus.COMPLETED);
        sagaInstanceRepository.save(sagaInstance);
    }
}
