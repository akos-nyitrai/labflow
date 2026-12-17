package com.akosnyitrai.labflow.dto;

import com.akosnyitrai.labflow.model.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        Role role,
        boolean active,
        Instant createdAt
) {
}
