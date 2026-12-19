package com.akosnyitrai.labflow.service;

import com.akosnyitrai.labflow.exception.DuplicateEmailException;
import com.akosnyitrai.labflow.exception.UserNotFoundException;
import com.akosnyitrai.labflow.model.Role;
import com.akosnyitrai.labflow.model.User;
import com.akosnyitrai.labflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(
            String firstName,
            String lastName,
            String email
    ) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required.");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required.");
        }

        String normalizedFirstName = firstName.strip();
        String normalizedLastName = lastName.strip();
        String normalizedEmail = email.toLowerCase(Locale.ROOT).strip();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException();
        }

        User newUser = new User(
                null,
                normalizedFirstName,
                normalizedLastName,
                normalizedEmail,
                Role.WORKER
        );

        return userRepository.save(newUser);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                    new UserNotFoundException(id));
    }

    public long getUserCount() {
        return userRepository.count();
    }

    public void deleteUser(Long id) {
        boolean deleted = userRepository.deleteById(id);

        if (!deleted) {
            throw new UserNotFoundException(id);
        }
    }

    public User deactivateUser(Long id) {
        User user = getUserById(id);
        user.deactivate();
        return userRepository.save(user);
    }

    public User activateUser(Long id) {
        User user = getUserById(id);
        user.activate();
        return userRepository.save(user);
    }
}
