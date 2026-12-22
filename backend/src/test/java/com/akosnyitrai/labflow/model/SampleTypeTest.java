package com.akosnyitrai.labflow.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SampleTypeTest {

    private SampleType water;

    @BeforeEach
    void setUp() {
        water = new SampleType(1L, "Water", false);
    }

    @Test
    void shouldCreateActiveSampleType() {
        assertTrue(water.isActive());
    }

    @Test
    void shouldNotRequireBatchNumberForWater() {
        assertFalse(water.isBatchNumberRequired());
    }

    @Test
    void shouldDeactivateSampleType() {
        water.deactivate();
        assertFalse(water.isActive());
    }

    @Test
    void shouldActivateSampleType() {
        water.deactivate();
        water.activate();
        assertTrue(water.isActive());
    }

    @Test
    void shouldRequireBatchNumberForBeverage() {
        SampleType beverage = new SampleType(1L, "Beverage", true);

        assertTrue(beverage.isBatchNumberRequired());
    }
}