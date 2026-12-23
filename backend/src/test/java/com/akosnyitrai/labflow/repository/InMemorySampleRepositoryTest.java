package com.akosnyitrai.labflow.repository;

import com.akosnyitrai.labflow.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemorySampleRepositoryTest {
    private InMemorySampleRepository repository;
    private Sample sample;

    @BeforeEach
    public void setUp() {
        repository = new InMemorySampleRepository();

        SampleType water = new SampleType(1L, "Water", false);

        SamplingPoint samplingPoint = new SamplingPoint(
                1L, "Water outlet A", "Main water supply outlet"
        );

        User worker = new User(
                1L, "John", "Doe", "john@example.com", Role.WORKER
        );

        sample = new Sample(
                null,
                water,
                samplingPoint,
                null,
                Instant.now(),
                worker,
                worker
        );
    }

    @Test
    void shouldStartWithEmptyRepository() {
        assertEquals(0, repository.count());
    }

    @Test
    void shouldGenerateIdWhenSavingNewSample() {
        Sample savedSample = repository.save(sample);

        assertEquals(1L, savedSample.getId());
    }

    @Test
    void shouldIncreaseCountWhenSavingSample() {
        repository.save(sample);

        assertEquals(1, repository.count());
    }

    @Test
    void shouldFindExistingSampleById() {
        Sample savedSample = repository.save(sample);

        Optional<Sample> result = repository.findById(savedSample.getId());

        assertTrue(result.isPresent());
        assertEquals(savedSample, result.orElseThrow());
    }

    @Test
    void shouldReturnEmptyOptionalForUnknownId() {
        Optional<Sample> result = repository.findById(999L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnTrueForExistingId() {
        Sample savedSample = repository.save(sample);

        assertTrue(repository.existsById(savedSample.getId()));
    }

    @Test
    void shouldReturnFalseForUnknownId() {
        assertFalse(repository.existsById(999L));
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertEquals(0, repository.count());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldReturnAllSavedSamples() {
        Sample firstSample = repository.save(sample);
        Sample secondSample = repository.save(sample);
        List<Sample> result = repository.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(firstSample));
        assertTrue(result.contains(secondSample));
    }

    @Test
    void shouldGenerateUniqueIdsForDifferentSamples() {
        Sample firstSample = repository.save(sample);
        Sample secondSample = repository.save(sample);

        assertNotEquals(firstSample.getId(), secondSample.getId());
    }

    @Test
    void shouldUpdateExistingSample() {
        Sample savedSample = repository.save(sample);
        Sample updatedSample = new Sample(
                savedSample.getId(),
                savedSample
        );

        updatedSample.startProcessing();
        repository.save(updatedSample);

        Optional<Sample> result = repository.findById(updatedSample.getId());

        assertTrue(result.isPresent());
        assertEquals(SampleStatus.IN_PROGRESS, result.orElseThrow().getStatus());
    }

    @Test
    void shouldNotIncreaseCountWhenUpdatingSample() {
        Sample savedSample = repository.save(sample);
        Sample updatedSample = new Sample(
                savedSample.getId(),
                savedSample
        );
        repository.save(updatedSample);

        assertEquals(1, repository.count());
    }

    @Test
    void shouldRejectUpdatingNonExistingSample() {
        Sample unknownSample = new Sample(999L, sample);

        assertThrows(IllegalArgumentException.class, () -> repository.save(unknownSample));
    }

    @Test
    void shouldFindSamplesByStatus() {
        Sample firstSample = repository.save(sample);
        Sample secondSample = repository.save(sample);
        Sample thirdSample = repository.save(sample);

        secondSample.startProcessing();
        repository.save(secondSample);

        thirdSample.cancel();
        repository.save(thirdSample);

        List<Sample> result = repository.findByStatus(
                SampleStatus.IN_PROGRESS
        );

        assertEquals(1, result.size());
        assertTrue(result.contains(secondSample));
    }

    @Test
    void shouldExcludeSamplesWithDifferentStatus() {
        Sample firstSample = repository.save(sample);
        Sample secondSample = repository.save(sample);
        Sample thirdSample = repository.save(sample);

        secondSample.startProcessing();
        repository.save(secondSample);

        thirdSample.cancel();
        repository.save(thirdSample);

        List<Sample> result = repository.findByStatus(
                SampleStatus.IN_PROGRESS
        );

        assertFalse(result.contains(firstSample));
        assertFalse(result.contains(thirdSample));
    }

    @Test
    void shouldReturnEmptyListWhenNoStatusMatches() {
        Sample firstSample = repository.save(sample);
        Sample secondSample = repository.save(sample);
        Sample thirdSample = repository.save(sample);

        secondSample.startProcessing();
        repository.save(secondSample);

        thirdSample.cancel();
        repository.save(thirdSample);

        List<Sample> result = repository.findByStatus(
                SampleStatus.APPROVED
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnMultipleSamplesWithSameStatus() {
        Sample firstSample = repository.save(sample);
        Sample secondSample = repository.save(sample);
        Sample thirdSample = repository.save(sample);

        secondSample.startProcessing();
        repository.save(secondSample);

        thirdSample.startProcessing();
        repository.save(thirdSample);

        List<Sample> result = repository.findByStatus(
                SampleStatus.IN_PROGRESS
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(thirdSample));
        assertTrue(result.contains(secondSample));
    }
}
