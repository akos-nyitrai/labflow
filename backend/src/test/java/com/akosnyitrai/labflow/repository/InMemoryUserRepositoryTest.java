package com.akosnyitrai.labflow.repository;

import com.akosnyitrai.labflow.model.Role;
import com.akosnyitrai.labflow.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryUserRepositoryTest {
    private UserRepository userRepository;
    private User testUser;

    @BeforeEach
    void setUserRepository() {
        userRepository = new InMemoryUserRepository();
        testUser = new User(
                null,
                "Akos",
                "Nyitrai",
                "akos@example.com",
                Role.WORKER
        );
    }

    @Test
    void shouldSaveUser() {
        //Act
        User savedUser = userRepository.save(testUser);

        //Assert
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
        assertTrue(userRepository.existsById(savedUser.getId()));
    }

    @Test
    void shouldGenerateUniqueIDs() {
        //Arrange
        User secondUser = new User(
                null,
                "Jane",
                "Doe",
                "jane@example.com",
                Role.ADMIN
        );

        //Act
        User firstSavedUser = userRepository.save(testUser);
        User secondSavedUser = userRepository.save(secondUser);

        //Assert
        assertNotEquals(firstSavedUser.getId(), secondSavedUser.getId());
    }

    @Test
    void shouldFindUserById() {
        //Arrange
        User savedUser = userRepository.save(testUser);

        //Act
        Optional<User> result = userRepository.findById(savedUser.getId());

        //Assert
        assertTrue(result.isPresent());
        assertEquals(savedUser.getId(), result.get().getId());
        assertEquals(savedUser.getEmail(), result.get().getEmail());
    }

    @Test
    void shouldReturnEmptyWhenUserDoesNotExist() {
        //Act
        Optional<User> result = userRepository.findById(999L);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAllUsers() {
        // Arrange
        User secondUser = new User(
                null,
                "Jane",
                "Doe",
                "jane@example.com",
                Role.ADMIN
        );

        User firstSavedUser = userRepository.save(testUser);
        User secondSavedUser = userRepository.save(secondUser);

        // Act
        List<User> result = userRepository.findAll();

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(firstSavedUser));
        assertTrue(result.contains(secondSavedUser));
    }

    @Test
    void shouldDeleteExistingUser() {
        //Act
        User savedUser = userRepository.save(testUser);
        boolean deleted = userRepository.deleteById(savedUser.getId());

        assertTrue(deleted);
        assertFalse(userRepository.existsById(savedUser.getId()));
    }

    @Test
    void shouldNotDeleteNonExistingUser() {
        boolean result = userRepository.deleteById(999L);
        assertFalse(result);
    }

    @Test
    void shouldCheckIfUserExists() {
        User savedUser = userRepository.save(testUser);
        assertTrue(userRepository.existsById(savedUser.getId()));
    }

    @Test
    void shouldCountUsers() {
        // Arrange
        User secondUser = new User(
                null,
                "Jane",
                "Doe",
                "jane@example.com",
                Role.ADMIN
        );

        userRepository.save(testUser);
        userRepository.save(secondUser);
        assertEquals(2, userRepository.count());
    }

    @Test
    void shouldUpdateExistingUser() {
        User savedUser = userRepository.save(testUser);
        User updatedUser = new User(
                savedUser.getId(),
                "Zhu",
                "Yuan",
                "zhuyuan@example.com",
                Role.WORKER
                );
        userRepository.save(updatedUser);
        Optional<User> result = userRepository.findById(savedUser.getId());
        assertTrue(result.isPresent());
        assertEquals(1, userRepository.count());
        assertEquals("Zhu", result.get().getFirstName());
        assertEquals("zhuyuan@example.com", result.get().getEmail());
    }

    @Test
    void shouldRejectUnknownId() {
        User unknownUser = new User(
                999L,
                "Unknown",
                "Unknown",
                "Unknown",
                Role.WORKER
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> userRepository.save(unknownUser)
        );
    }

    @Test
    void shouldPreserveCreationTimestamp() {
        User savedUser = userRepository.save(testUser);
        assertEquals(
                testUser.getCreatedAt(),
                savedUser.getCreatedAt()
        );
    }

    @Test
    void shouldPreserveInactiveStatus() {
        testUser.deactivate();
        User savedUser = userRepository.save(testUser);
        assertFalse(savedUser.isActive());
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {
        userRepository.save(testUser);

        assertTrue(userRepository.existsByEmail("akos@example.com"));
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {
        userRepository.save(testUser);

        assertFalse(userRepository.existsByEmail("jane@example.com"));
    }

    @Test
    void shouldFindEmailIgnoringCase() {
        userRepository.save(testUser);

        User upperCaseUser = new User(
                null,
                "AKOS",
                "NYITRAI",
                "AKOS@EXAMPLE.COM",
                Role.ADMIN
        );

        assertTrue(userRepository.existsByEmail(upperCaseUser.getEmail()));
    }
}
