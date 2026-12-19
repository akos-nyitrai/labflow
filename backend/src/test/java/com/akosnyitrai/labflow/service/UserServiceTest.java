package com.akosnyitrai.labflow.service;

import com.akosnyitrai.labflow.exception.DuplicateEmailException;
import com.akosnyitrai.labflow.exception.UserNotFoundException;
import com.akosnyitrai.labflow.model.Role;
import com.akosnyitrai.labflow.model.User;
import com.akosnyitrai.labflow.repository.InMemoryUserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.annotation.Testable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {
    private UserService userService;

    @BeforeEach
    public void setUpUserService() {
        userService = new UserService(new InMemoryUserRepository());
    }

    @Test
    void shouldRegisterUser() {
        User registeredUser = userService.registerUser(
                "Akos",
                "Nyitrai",
                "akos@example.com"
        );

        assertNotNull(registeredUser);
        assertNotNull(registeredUser.getId());
        assertEquals("akos@example.com", registeredUser.getEmail());
        assertEquals(1, userService.getUserCount());
    }

    @Test
    void shouldAssignWorkerRoleByDefault() {
        User registeredUser = userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        assertEquals(Role.WORKER, registeredUser.getRole());
    }

    @Test
    void shouldRegisterActiveUser() {
        User registeredUser = userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        assertTrue(registeredUser.isActive());
    }

    @Test
    void shouldRejectDuplicateEmail() {
        userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        assertThrows(DuplicateEmailException.class,
                () -> userService.registerUser("a", "a", "akos@example.com"));
        assertEquals(1, userService.getUserCount());
    }

    @Test
    void shouldRejectDuplicateEmailIgnoringCase() {
        userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        assertThrows(DuplicateEmailException.class,
                () -> userService.registerUser("a", "a", "AKOs@example.com"));
        assertEquals(1, userService.getUserCount());
    }

    @Test
    void shouldReturnAllUsers() {
        User firstUser = userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        User secondUser = userService.registerUser(
                "Jane", "Doe", "jane@example.com"
        );

        List<User> users = userService.getAllUsers();

        assertEquals(2, users.size());
        assertTrue(users.contains(firstUser));
        assertTrue(users.contains(secondUser));
    }

    @Test
    void shouldFindUserById() {
        User registeredUser1 = userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        User foundUser1 = userService.getUserById(
                registeredUser1.getId()
        );

        User  registeredUser2 = userService.registerUser(
                "Jane", "Doe", "jane@example.com"
        );

        User foundUser2 = userService.getUserById(
                registeredUser2.getId()
        );

        assertEquals(registeredUser1.getId(), foundUser1.getId());
        assertEquals(registeredUser1.getEmail(), foundUser1.getEmail());
        assertEquals(registeredUser2.getId(), foundUser2.getId());
        assertEquals(registeredUser2.getEmail(), foundUser2.getEmail());
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        assertThrows(UserNotFoundException.class,
                () -> userService.getUserById(999L));
    }

    @Test
    void shouldReturnCorrectUserCount() {
        assertEquals(0, userService.getUserCount());

        userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        assertEquals(1, userService.getUserCount());

        userService.registerUser(
                "Jane", "Doe", "jane@example.com"
        );

        assertEquals(2, userService.getUserCount());
    }

    @Test
    void shouldDeleteUser() {
        User registeredUser = userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );
        userService.deleteUser(registeredUser.getId());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(registeredUser.getId()));
    }

    @Test
    void shouldThrowWhenDeletingNonExistingUser() {
        assertThrows(UserNotFoundException.class,
                () ->userService.deleteUser(999L));
    }

    @Test
    void shouldDeactivateUser() {
        User registeredUser = userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        userService.deactivateUser(registeredUser.getId());

        User result = userService.getUserById(registeredUser.getId());
        assertFalse(result.isActive());
    }

    @Test
    void shouldActivateUser() {
        User registeredUser = userService.registerUser(
                "Akos", "Nyitrai", "akos@example.com"
        );

        userService.deactivateUser(registeredUser.getId());
        userService.activateUser(registeredUser.getId());

        User result = userService.getUserById(registeredUser.getId());
        assertTrue(result.isActive());
    }

    @Test
    void shouldThrowWhenDeactivatingNonExistingUser() {
        assertThrows(UserNotFoundException.class,
                () ->  userService.deactivateUser(999L));
    }

    @Test
    void shouldThrowWhenActivatingNonExistingUser() {
        assertThrows(UserNotFoundException.class,
                () ->  userService.activateUser(999L));
    }

    @Test
    void shouldRemoveWhitespaceFromNames() {
        User registeredUser = userService.registerUser(
                "  Akos  ",
                "  Nyitrai  ",
                "akos@example.com"
        );

        User result = userService.getUserById(registeredUser.getId());
        assertEquals("Akos", result.getFirstName());
        assertEquals("Nyitrai", result.getLastName());
    }

    @Test
    void shouldNormalizeEmailToLowerCase() {
        User registeredUser = userService.registerUser(
                "Akos",
                "Nyitrai",
                "AKOS@EXAMPLE.COM"
        );

        User result = userService.getUserById(registeredUser.getId());
        assertEquals("akos@example.com", result.getEmail());
    }

    @Test
    void shouldRejectNullEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Akos",
                        "Nyitrai",
                        null
                ));
    }

    @Test
    void shouldRejectBlankFirstName() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "",
                        "Nyitrai",
                        "akos@example.com"
                ));
    }

    @Test
    void shouldRejectBlankLastName() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Akos",
                        "",
                        "akos@example.com"
                ));
    }

    @Test
    void shouldRejectNullFirstName() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        null,
                        "Nyitrai",
                        "akos@example.com"
                ));
    }

    @Test
    void shouldRejectNullLastName() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Akos",
                        null,
                        "akos@example.com"
                ));
    }

    @Test
    void shouldRejectDuplicateEmailWithWhitespace() {
        userService.registerUser(
                "Akos",
                "Nyitrai",
                "akos@example.com"
        );

        assertThrows(DuplicateEmailException.class,
                () -> userService.registerUser(
                        "John",
                        "Doe",
                        "  akos@example.com  "
                ));
    }

    @Test
    void shouldIncludeUserIdInNotFoundExceptionMessage() {
        UserNotFoundException exception =
                assertThrows(UserNotFoundException.class,
                        () -> userService.getUserById(999L));
        assertEquals("User with ID 999 was not found.", exception.getMessage());
    }
}
