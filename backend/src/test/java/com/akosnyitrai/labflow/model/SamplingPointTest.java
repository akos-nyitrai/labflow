package com.akosnyitrai.labflow.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SamplingPointTest {
    private SamplingPoint samplingPoint;

    @BeforeEach
    public void setUp() {
        samplingPoint = new SamplingPoint(1L, "Water outlet A", "Main water supply outlet");
    }

    @Test
    void shouldCreateActiveSamplingPoint() {
        assertTrue(samplingPoint.isActive());
    }

    @Test
    void shouldDeactivateSamplingPoint() {
        samplingPoint.deactivate();
        assertFalse(samplingPoint.isActive());
    }

    @Test
    void shouldReactivateSamplingPoint() {
        samplingPoint.deactivate();
        samplingPoint.activate();
        assertTrue(samplingPoint.isActive());
    }

    @Test
    void shouldUpdateName() {
        samplingPoint.setName("Water outlet B");
        assertEquals("Water outlet B", samplingPoint.getName());
    }

    @Test
    void shouldUpdateDescription() {
        samplingPoint.setDescription("Secondary water supply outlet");
        assertEquals("Secondary water supply outlet", samplingPoint.getDescription());
    }
}
