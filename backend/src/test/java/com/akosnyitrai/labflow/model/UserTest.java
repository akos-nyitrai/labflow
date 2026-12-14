package com.akosnyitrai.labflow.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {
    private User testUser;

    @BeforeEach
    void setUser() {
        testUser = new User(1L,"Akos", "Nyitrai", "akos@example.com", Role.WORKER);
    }

    @Test
    void shouldCreateActiveUser() {
        boolean result = testUser.isActive();
        assertTrue(result);
    }

    @Test
    void shouldReturnFullName() {
        String response = testUser.getFullName();
        assertEquals("Akos Nyitrai", response);
    }

    @Test
    void shouldDeactivateUser() {
        testUser.deactivate();
        assertFalse(testUser.isActive());
    }

    @Test
    void shouldReactivateUser() {
        testUser.deactivate();
        testUser.activate();
        assertTrue(testUser.isActive());
    }

    @Test
    void shouldAssignCreationTimestamp() {
        Instant response = testUser.getCreatedAt();
        assertNotNull(response);
    }

    @Test
    void shouldAssignCorrectRole() {
        Role response = testUser.getRole();
        assertEquals(Role.WORKER, response);
    }
}
