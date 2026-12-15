package com.akosnyitrai.labflow.repository;

import com.akosnyitrai.labflow.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);

    Optional<User> findById(Long id);

    List<User> findAll();

    boolean deleteById(Long id);

    boolean existsById(Long id);

    long count();

    boolean existsByEmail(String email);
}
