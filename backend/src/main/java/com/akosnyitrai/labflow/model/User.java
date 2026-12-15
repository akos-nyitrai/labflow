package com.akosnyitrai.labflow.model;

import java.time.Instant;

public class User {
    private final Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private boolean active;
    private final Instant createdAt;

    public User(Long id, String firstName, String lastName, String email, Role role) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.active = true;
        this.createdAt = Instant.now();
    }

    public User(Long id, User original) {
        this.id = id;
        this.firstName = original.getFirstName();
        this.lastName = original.getLastName();
        this.email = original.getEmail();
        this.role = original.getRole();
        this.active = original.isActive();
        this.createdAt = original.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
