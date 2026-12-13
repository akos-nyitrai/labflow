package com.akosnyitrai.labflow.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTest {
    private HealthController healthController;

    @BeforeEach
    void setUp() {
        healthController = new HealthController();
    }

    @Test
    void shouldReturnUpStatus() {
        // Act
        Map<String, String> response = healthController.health();
        // Assert
        assertEquals("UP", response.get("status"));
    }

    @Test
    void shouldReturnCorrectApplicationName() {
        Map<String, String> response = healthController.health();
        assertEquals("LabFlow", response.get("application"));
    }

    @Test
    void shouldReturnCorrectVersion() {
        Map<String, String> response = healthController.health();
        assertEquals("0.0.1", response.get("version"));
    }

    @Test
    void shouldReturnTimeStamp() {
        Map<String, String> response = healthController.health();
        assertDoesNotThrow(() -> Instant.parse(response.get("timestamp")));
    }
}
