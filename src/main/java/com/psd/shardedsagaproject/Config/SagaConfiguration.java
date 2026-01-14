package com.psd.shardedsagaproject.Config;

import com.psd.shardedsagaproject.Services.Saga.SagaStepInterface;
import com.psd.shardedsagaproject.Services.Saga.Steps.CreditDestinationWalletStep;
import com.psd.shardedsagaproject.Services.Saga.Steps.DebitSourceWalletStep;
import com.psd.shardedsagaproject.Services.Saga.Steps.SagaStepFactory;
import com.psd.shardedsagaproject.Services.Saga.Steps.UpdateTransactionStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class SagaConfiguration {

    @Bean
    public Map<String, SagaStepInterface> sagaStepMap(
            DebitSourceWalletStep debitSourceWalletStep,
            CreditDestinationWalletStep creditDestinationWalletStep,
            UpdateTransactionStatus updateTransactionStatus
    ){
        Map<String, SagaStepInterface> map = new HashMap<>();
        map.put(SagaStepFactory.SagaStepType.DEBIT_SOURCE_WALLET_STEP.toString(),debitSourceWalletStep);
        map.put(SagaStepFactory.SagaStepType.CREDIT_DESTINATION_WALLET_STEP.toString(),creditDestinationWalletStep);
        map.put(SagaStepFactory.SagaStepType.UPDATE_TRANSACTION_STATUS_STEP.toString(),updateTransactionStatus);

        return map;
    }
}
