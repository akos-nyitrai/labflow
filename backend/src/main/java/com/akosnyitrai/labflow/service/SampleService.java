package com.akosnyitrai.labflow.service;

import com.akosnyitrai.labflow.exception.SampleNotFoundException;
import com.akosnyitrai.labflow.model.*;
import com.akosnyitrai.labflow.repository.SampleRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class SampleService {
    private final SampleRepository sampleRepository;

    public SampleService(SampleRepository sampleRepository) {
        this.sampleRepository = sampleRepository;
    }

    public List<Sample> getAllSamples() {
        return sampleRepository.findAll();
    }

    public long getSampleCount() {
        return sampleRepository.count();
    }

    public List<Sample> getSamplesByStatus(SampleStatus status) {
        return sampleRepository.findByStatus(status);
    }

    public Sample registerSample(
            SampleType sampleType,
            SamplingPoint samplingPoint,
            String batchNumber,
            Instant sampledAt,
            User sampledBy,
            User registeredBy
    ) {

        if (!sampleType.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot register a sample with an inactive sample type."
            );
        }

        if (!samplingPoint.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot register a sample at an inactive sampling point."
            );
        }

        Sample newSample = new Sample(
                null,
                sampleType,
                samplingPoint,
                batchNumber,
                sampledAt,
                sampledBy,
                registeredBy
        );

        return sampleRepository.save(newSample);
    }

    public Sample getSampleById(Long id) {
        return sampleRepository.findById(id)
                .orElseThrow(() ->
                        new SampleNotFoundException(id));
    }

    public Sample startProcessing(Long id) {
        Sample sample = getSampleById(id);
        sample.startProcessing();
        return sampleRepository.save(sample);
    }

    public Sample completeProcessing(Long id) {
        Sample sample = getSampleById(id);
        sample.completeProcessing();
        return sampleRepository.save(sample);
    }

    public Sample reopen(Long id) {
        Sample sample = getSampleById(id);
        sample.reopen();
        return sampleRepository.save(sample);
    }

    public Sample approve(Long id) {
        Sample sample = getSampleById(id);
        sample.approve();
        return sampleRepository.save(sample);
    }

    public Sample cancel(Long id) {
        Sample sample = getSampleById(id);
        sample.cancel();
        return sampleRepository.save(sample);
    }
}
