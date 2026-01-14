package com.psd.shardedsagaproject.Services.Saga.Steps;

import com.psd.shardedsagaproject.Entities.SagaInstance;
import com.psd.shardedsagaproject.Services.Saga.SagaContext;

public interface SagaOrchestrator {

    Long startSaga(SagaContext context);

    boolean executeStep(Long sagaInstanceId, String stepName);

    boolean compensateStep(Long sagaInstanceId, String stepName);

    SagaInstance getSagaInstance(Long sagaInstanceId);

    void compensateSaga(Long sagaInstanceId);

    void failSaga(Long sagaInstanceId);

    void completeSaga(Long sagaInstanceId);

}
