package com.akosnyitrai.labflow.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class CreateUserRequestTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldAcceptValidUserRequest() {
        // Arrange
        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                "Nyitrai",
                "akos@example.com"
        );

        // Act
        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void shouldRejectBlankFirstName(String firstName) {

        CreateUserRequest request = new CreateUserRequest(
                firstName,
                "Nyitrai",
                "akos@example.com"
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void shouldRejectBlankLastName(String lastName) {
        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                lastName,
                "akos@example.com"
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void shouldRejectBlankEmail(String email) {
        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                "Nyitrai",
                email
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "invalid",
            "invalid@",
            "@example.com",
            "invalid email"
    })
    void shouldRejectInvalidEmailFormat(String email) {
        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                "Nyitrai",
                email
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldRejectTooLongFirstName() {
        String name = "A".repeat(51);

        CreateUserRequest request = new CreateUserRequest(
                name,
                "Nyitrai",
                "fake@example.com"
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldRejectTooLongLastName() {
        String name = "A".repeat(51);

        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                name,
                "fake@example.com"
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldAcceptMaximumLengthFirstName() {
        String name = "A".repeat(50);

        CreateUserRequest request = new CreateUserRequest(
                name,
                "Nyitrai",
                "fake@example.com"
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptMaximumLengthLastName() {
        String name = "A".repeat(50);

        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                name,
                "fake@example.com"
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ákos", "Jean-Pierre", "O'Connor"})
    void shouldAcceptInternationalNames(String internationalName) {
        CreateUserRequest request = new CreateUserRequest(
                internationalName,
                "lastName",
                "inter@national.com"
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptMaximumLengthEmail() {
        String email = "a".repeat(60)
                + "@"
                + "b".repeat(63)
                + "."
                + "c".repeat(63)
                + "."
                + "d".repeat(61)
                + ".com";

        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                "Nyitrai",
                email
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertEquals(254, email.length());
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectTooLongEmail() {
        String email = "a".repeat(60)
                + "@"
                + "b".repeat(63)
                + "."
                + "c".repeat(63)
                + "."
                + "d".repeat(62)
                + ".com";

        CreateUserRequest request = new CreateUserRequest(
                "Akos",
                "Nyitrai",
                email
        );

        Set<ConstraintViolation<CreateUserRequest>> violations =
                validator.validate(request);

        assertEquals(255, email.length());
        assertFalse(violations.isEmpty());
    }
}
