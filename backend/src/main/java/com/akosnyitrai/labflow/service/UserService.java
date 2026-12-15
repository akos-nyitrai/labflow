package com.akosnyitrai.labflow.service;

import com.akosnyitrai.labflow.model.Role;
import com.akosnyitrai.labflow.model.User;
import com.akosnyitrai.labflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists!");
        }

        User newUser = new User(
                null,
                firstName,
                lastName,
                email,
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
                    new IllegalArgumentException("User with id " + id + " not found"));
    }

    public long getUserCount() {
        return userRepository.count();
    }

    public void deleteUser(Long id) {
        boolean deleted = userRepository.deleteById(id);

        if (!deleted) {
            throw new IllegalArgumentException(
                    "User with ID " + id + " not found"
            );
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
