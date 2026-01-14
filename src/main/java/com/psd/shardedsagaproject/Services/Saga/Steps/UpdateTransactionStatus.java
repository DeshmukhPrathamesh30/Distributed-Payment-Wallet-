package com.psd.shardedsagaproject.Services.Saga.Steps;

import com.psd.shardedsagaproject.Entities.Transaction;
import com.psd.shardedsagaproject.Entities.TransactionStatus;
import com.psd.shardedsagaproject.Repositories.TransactionRepository;
import com.psd.shardedsagaproject.Services.Saga.SagaContext;
import com.psd.shardedsagaproject.Services.Saga.SagaStepInterface;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateTransactionStatus implements SagaStepInterface {

    private final TransactionRepository transactionRepository;

    @Override
    public boolean execute(SagaContext context) {
        Long transactionId = context.getLong("transactionId");

        log.info("Updating transaction status for transaction {} ", transactionId);

        Transaction transaction =transactionRepository.findById(transactionId)
                .orElseThrow(()-> new RuntimeException("Transaction Not Found"));

        context.put("originalTransactionStatus", transaction.getStatus());

        transaction.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(transaction);

        log.info("Transaction status updated for transaction {}", transactionId);
        context.put("transactionStatusAfterUpdate",transaction.getStatus());
        log.info("Update Transaction Status Step executed successfully");

        return true;
    }

    @Override
    public boolean compensate(SagaContext context) {
        Long transactionId = context.getLong("transactionId");

        TransactionStatus originalTransactionStatus = TransactionStatus.valueOf(context.getString("originalTransactionStatus"));

        log.info("Compensating Transaction Status for transaction {}", transactionId);

        Transaction transaction =transactionRepository.findById(transactionId)
                .orElseThrow(()-> new RuntimeException("Transaction Not Found"));

        transaction.setStatus(originalTransactionStatus);
        transactionRepository.save(transaction);

        log.info(" Transaction Status compensated for transaction {}", transactionId);

        return false;
    }

    @Override
    public String getStepName() {
        return SagaStepFactory.SagaStepType.UPDATE_TRANSACTION_STATUS_STEP.toString();
    }
}
