package com.akosnyitrai.labflow.model;

import java.time.Instant;

public class Sample {
    private final Long id;
    private SampleType sampleType;
    private SamplingPoint samplingPoint;
    private String batchNumber;
    private Instant sampledAt;
    private User sampledBy;
    private User registeredBy;
    private final Instant registeredAt;
    private SampleStatus status;

    public Sample(Long id,
                  SampleType sampleType,
                  SamplingPoint samplingPoint,
                  String batchNumber,
                  Instant sampledAt,
                  User sampledBy,
                  User registeredBy
    ) {
        if (sampleType.isBatchNumberRequired()
                && (batchNumber == null || batchNumber.isBlank())) {
            throw new IllegalArgumentException(
                    "Batch number is required for this sample type."
            );
        }

        if (!sampleType.isBatchNumberRequired()
            && batchNumber != null) {
            throw new IllegalArgumentException(
                    "Batch number is not applicable for this sample type."
            );
        }

        this.id = id;
        this.sampleType = sampleType;
        this.samplingPoint = samplingPoint;
        this.batchNumber = batchNumber;
        this.sampledAt = sampledAt;
        this.sampledBy = sampledBy;
        this.registeredBy = registeredBy;
        this.registeredAt = Instant.now();
        this.status = SampleStatus.REGISTERED;
    }

    public Sample(Long id, Sample original) {
        this.id = id;
        this.sampleType = original.getSampleType();
        this.samplingPoint = original.getSamplingPoint();
        this.batchNumber = original.getBatchNumber();
        this.sampledAt = original.getSampledAt();
        this.sampledBy = original.getSampledBy();
        this.registeredBy = original.getRegisteredBy();
        this.registeredAt =  original.getRegisteredAt();
        this.status = original.getStatus();
    }

    public Long getId() {
        return id;
    }

    public SampleType getSampleType() {
        return sampleType;
    }

    public SamplingPoint getSamplingPoint() {
        return samplingPoint;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public Instant getSampledAt() {
        return sampledAt;
    }

    public User getSampledBy() {
        return sampledBy;
    }

    public User getRegisteredBy() {
        return registeredBy;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public SampleStatus getStatus() {
        return status;
    }

    public void startProcessing() {
        if (status != SampleStatus.REGISTERED) {
            throw new IllegalStateException(
                    "Only registered samples can be started."
            );
        }

        status = SampleStatus.IN_PROGRESS;
    }

    public void completeProcessing() {
        if (status != SampleStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Only samples in progress can be completed."
            );
        }

        status = SampleStatus.COMPLETED;
    }

    public void reopen() {
        if (status != SampleStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Only completed samples can be reopened."
            );
        }

        status = SampleStatus.IN_PROGRESS;
    }

    public void approve() {
        if (status != SampleStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Only completed samples can be approved."
            );
        }

        status = SampleStatus.APPROVED;
    }

    public void cancel() {
        if (status != SampleStatus.IN_PROGRESS && status != SampleStatus.REGISTERED) {
            throw new IllegalStateException(
                    "Only registered samples or samples in progress can be cancelled."
            );
        }

        status = SampleStatus.CANCELLED;
    }
}
