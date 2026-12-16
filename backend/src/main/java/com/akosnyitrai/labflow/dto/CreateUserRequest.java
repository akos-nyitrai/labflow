package com.akosnyitrai.labflow.dto;

public record CreateUserRequest(
        String firstName,
        String lastName,
        String email
) {
}
