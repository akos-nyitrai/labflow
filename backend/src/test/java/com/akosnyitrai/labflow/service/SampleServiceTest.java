package com.akosnyitrai.labflow.service;

import com.akosnyitrai.labflow.exception.SampleNotFoundException;
import com.akosnyitrai.labflow.model.*;
import com.akosnyitrai.labflow.repository.InMemorySampleRepository;
import com.akosnyitrai.labflow.repository.SampleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SampleServiceTest {
    private SampleRepository repository;
    private SampleService sampleService;
    private SampleType water;
    private SamplingPoint outlet;
    private User worker;

    private Sample registerWaterSample() {
        return sampleService.registerSample(
                water,
                outlet,
                null,
                Instant.now(),
                worker,
                worker
        );
    }

    @BeforeEach
    public void setup() {
        repository = new InMemorySampleRepository();
        sampleService = new SampleService(repository);
        water = new SampleType(1L, "Water", false);
        outlet = new SamplingPoint(
                1L, "Water outlet A", "Main water supply outlet"
        );
        worker = new User(
                1L, "John", "Doe", "john@example.com", Role.WORKER
        );
    }

    @Test
    void shouldRegisterSample() {
        Sample registeredSample = registerWaterSample();

        assertNotNull(registeredSample);
        assertNotNull(registeredSample.getId());
        assertEquals(1, sampleService.getSampleCount());
    }

    @Test
    void shouldRejectInactiveSampleType() {
        water.deactivate();
        assertThrows(
                IllegalArgumentException.class,
                this::registerWaterSample
        );
        assertEquals(0, sampleService.getSampleCount());
    }

    @Test
    void shouldRejectInactiveSamplingPoint() {
        outlet.deactivate();
        assertThrows(
                IllegalArgumentException.class,
                this::registerWaterSample
        );
        assertEquals(0, sampleService.getSampleCount());
    }

    @Test
    void shouldFindRegisteredSampleById() {
        Sample registeredSample1 = registerWaterSample();
        Sample registeredSample2 = registerWaterSample();
        Sample result1 = sampleService.getSampleById(registeredSample1.getId());
        Sample result2 = sampleService.getSampleById(registeredSample2.getId());

        assertEquals(registeredSample1.getId(), result1.getId());
        assertEquals(registeredSample2.getId(), result2.getId());
        assertEquals(2, sampleService.getSampleCount());
    }

    @Test
    void shouldThrowWhenSampleDoesNotExist() {
        assertThrows(
                SampleNotFoundException.class,
                () -> sampleService.getSampleById(999L)
        );
    }

    @Test
    void shouldReturnAllRegisteredSamples() {
        Sample firstSample = registerWaterSample();
        Sample secondSample = registerWaterSample();

        List<Sample> samples = sampleService.getAllSamples();

        assertEquals(2, samples.size());
        assertTrue(samples.contains(firstSample));
        assertTrue(samples.contains(secondSample));
    }

    @Test
    void shouldReturnEmptyListWhenNoSamplesExist() {
        List<Sample> samples = sampleService.getAllSamples();

        assertTrue(samples.isEmpty());
    }

    @Test
    void shouldStartProcessingRegisteredSample() {
        Sample sample = registerWaterSample();

        Sample result = sampleService.startProcessing(sample.getId());

        assertEquals(SampleStatus.IN_PROGRESS, result.getStatus());
    }

    @Test
    void shouldCompleteSampleInProgress() {
        Sample sample = registerWaterSample();
        sampleService.startProcessing(sample.getId());

        Sample result = sampleService.completeProcessing(sample.getId());

        assertEquals(SampleStatus.COMPLETED, result.getStatus());
    }

    @Test
    void shouldReopenCompletedSample() {
        Sample sample = registerWaterSample();
        sampleService.startProcessing(sample.getId());
        sampleService.completeProcessing(sample.getId());

        Sample result = sampleService.reopen(sample.getId());

        assertEquals(SampleStatus.IN_PROGRESS, result.getStatus());
    }

    @Test
    void shouldThrowWhenStartingNonExistingSample() {
        assertThrows(
                SampleNotFoundException.class,
                () -> sampleService.startProcessing(999L));
    }

    @Test
    void shouldApproveCompletedSample() {
        Sample sample = registerWaterSample();
        sampleService.startProcessing(sample.getId());
        sampleService.completeProcessing(sample.getId());
        Sample result = sampleService.approve(sample.getId());

        assertEquals(SampleStatus.APPROVED, result.getStatus());
    }

    @Test
    void shouldCancelRegisteredSample() {
        Sample sample = registerWaterSample();

        Sample result = sampleService.cancel(sample.getId());

        assertEquals(SampleStatus.CANCELLED, result.getStatus());
    }

    @Test
    void shouldCancelSampleInProgress() {
        Sample sample = registerWaterSample();
        sampleService.startProcessing(sample.getId());

        Sample result = sampleService.cancel(sample.getId());

        assertEquals(SampleStatus.CANCELLED, result.getStatus());
    }

    @Test
    void shouldRejectApprovingRegisteredSample() {
        Sample sample = registerWaterSample();

        assertThrows(
                IllegalStateException.class,
                () -> sampleService.approve(sample.getId())
        );
    }

    @Test
    void shouldRejectCancellingApprovedSample() {
        Sample sample = registerWaterSample();
        sampleService.startProcessing(sample.getId());
        sampleService.completeProcessing(sample.getId());
        sampleService.approve(sample.getId());

        assertThrows(
                IllegalStateException.class,
                () -> sampleService.cancel(sample.getId())
        );
    }

    @Test
    void shouldReturnSamplesByStatus() {
        Sample firstSample = registerWaterSample();
        Sample secondSample = registerWaterSample();
        Sample thirdSample = registerWaterSample();

        sampleService.startProcessing(firstSample.getId());

        List<Sample> samples = sampleService.getSamplesByStatus(SampleStatus.IN_PROGRESS);

        assertEquals(1, samples.size());
        assertTrue(samples.contains(firstSample));
        assertFalse(samples.contains(secondSample));
    }

    @Test
    void shouldReturnEmptyListWhenNoSamplesMatchStatus() {
        Sample firstSample = registerWaterSample();
        Sample secondSample = registerWaterSample();

        List<Sample> samples = sampleService.getSamplesByStatus(SampleStatus.APPROVED);

        assertTrue(samples.isEmpty());
    }

    @Test
    void shouldReturnMultipleSamplesWithSameStatus() {
        Sample firstSample = registerWaterSample();
        Sample secondSample = registerWaterSample();
        Sample thirdSample = registerWaterSample();
        sampleService.startProcessing(firstSample.getId());

        List<Sample> samples = sampleService.getSamplesByStatus(SampleStatus.REGISTERED);

        assertEquals(2, samples.size());
        assertTrue(samples.contains(secondSample));
        assertTrue(samples.contains(thirdSample));
    }

    @Test
    void shouldExcludeCompletedSamplesFromInProgressResults()  {
        Sample firstSample = registerWaterSample();
        Sample secondSample = registerWaterSample();

        sampleService.startProcessing(firstSample.getId());
        sampleService.completeProcessing(firstSample.getId());
        sampleService.startProcessing(secondSample.getId());

        List<Sample> samples = sampleService.getSamplesByStatus(SampleStatus.IN_PROGRESS);

        assertEquals(1, samples.size());
        assertTrue(samples.contains(secondSample));
        assertFalse(samples.contains(firstSample));
    }
}
