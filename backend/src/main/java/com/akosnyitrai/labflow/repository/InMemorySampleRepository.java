package com.akosnyitrai.labflow.repository;

import com.akosnyitrai.labflow.model.Sample;
import com.akosnyitrai.labflow.model.SampleStatus;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemorySampleRepository implements SampleRepository {
    private final Map<Long, Sample> samples = new HashMap<>();
    private long nextId = 1L;

    @Override
    public Sample save(Sample sample) {
        if (sample.getId() == null) {
            Sample newSample = new Sample(nextId++, sample);

            samples.put(newSample.getId(), newSample);

            return newSample;
        }

        if (!existsById(sample.getId())) {
            throw new IllegalArgumentException("Cannot update a sample that does not exist.");
        }

        samples.put(sample.getId(), sample);
        return sample;
    }

    @Override
    public Optional<Sample> findById(Long id) {
        return Optional.ofNullable(samples.get(id));
    }

    @Override
    public List<Sample> findAll() {
        return List.copyOf(samples.values());
    }

    @Override
    public boolean existsById(Long id) {
        return samples.containsKey(id);
    }

    @Override
    public long count() {
        return samples.size();
    }

    @Override
    public List<Sample> findByStatus(SampleStatus status) {
        return samples
                .values()
                .stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }
}
