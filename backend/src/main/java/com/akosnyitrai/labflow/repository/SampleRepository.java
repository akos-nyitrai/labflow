package com.akosnyitrai.labflow.repository;

import com.akosnyitrai.labflow.model.Sample;
import com.akosnyitrai.labflow.model.SampleStatus;

import java.util.List;
import java.util.Optional;

public interface SampleRepository {
    Sample save(Sample sample);

    Optional<Sample> findById(Long id);

    List<Sample> findAll();

    boolean existsById(Long id);

    long count();

    List<Sample> findByStatus(SampleStatus status);
}
