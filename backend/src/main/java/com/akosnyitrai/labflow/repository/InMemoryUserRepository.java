package com.akosnyitrai.labflow.repository;

import com.akosnyitrai.labflow.model.User;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryUserRepository implements UserRepository{
    private final Map<Long, User> users = new HashMap<>();
    private long nextId = 1L;

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            User newUser = new User(nextId++, user);
            users.put(newUser.getId(), newUser);
            return newUser;
        } else if (existsById(user.getId())) {
            users.put(user.getId(), user);
            return user;
        }
        throw new IllegalArgumentException("User with ID " + user.getId() + " does not exist.");
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(users.values());
    }

    @Override
    public boolean deleteById(Long id) {
        return users.remove(id) != null;
    }

    @Override
    public boolean existsById(Long id) {
        return users.containsKey(id);
    }

    @Override
    public long count() {
        return users.size();
    }

    @Override
    public boolean existsByEmail(String email) {
        return users.values().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }
}
