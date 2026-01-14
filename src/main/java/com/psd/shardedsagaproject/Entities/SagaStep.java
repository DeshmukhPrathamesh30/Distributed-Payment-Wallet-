package com.psd.shardedsagaproject.Entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "saga_step")
public class SagaStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "saga_instance_id", nullable = false)
    private Long sagaInstanceId;

    @Column(name = "step_name", nullable = false)
    private String stepName;

    @Enumerated
    @Column(name = "step_status", nullable = false)
    private StepStatus status;

    @Column(name = "error_message", nullable = false)
    private String errorMessage;

    //json step data
    @Column(name = "step_data", columnDefinition = "json")
    private String stepData;

    public void markAsCompensated()
    {
        this.status = StepStatus.COMPENSATED;
    }
    public void markAsFailed()
    {
        this.status = StepStatus.FAILED;
    }

    public void markAsPending()
    {
        this.status = StepStatus.PENDING;
    }
    public void markAsCompeleted()
    {
        this.status = StepStatus.COMPLETED;
    }
    public void markAsCompensating()
    {
        this.status = StepStatus.COMPENSATING;
    }
    public void markAsRunning()
    {
        this.status = StepStatus.RUNNING;
    }

}
