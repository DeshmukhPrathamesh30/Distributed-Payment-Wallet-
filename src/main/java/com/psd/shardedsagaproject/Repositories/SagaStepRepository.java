package com.psd.shardedsagaproject.Repositories;

import com.psd.shardedsagaproject.Entities.SagaStep;
import com.psd.shardedsagaproject.Entities.StepStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SagaStepRepository extends JpaRepository<SagaStep,Long> {

    List<SagaStep> findBySagaInstanceId(Long sagaInsatnceId);

    List<SagaStep> findBySagaInstanceIdAndStatus(Long sagaInsatnceId, StepStatus status);

    Optional<SagaStep> findBySagaInstanceIdAndStepNameAndStatus(Long sagaInstanceId, String stepName, StepStatus status);

    @Query("SELECT s FROM SagaStep s WHERE s.sagaInstanceId = : sagaInsatnceId AND s.status = StepStatus.COMPLETED")
    List<SagaStep> findCompletedStepsBySagaInstanceId(@Param("sagaInsatnceId") Long sagaInsatnceId);

//    @Query("SELECT s FROM SagaStep s WHERE s.sagaInstanceId = : sagaInsatnceId AND s.status = SagaStatus.COMPLETED")
//    List<SagaStep> findCompletedOrCompensatedStepsBySagaInstanceId(@Param("sagaInsatnceId") Long sagaInsatnceId);


}
