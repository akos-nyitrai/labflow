package com.akosnyitrai.labflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "First name is required.")
        @Size(max = 50, message = "First name cannot exceed 50 characters.")
        String firstName,

        @NotBlank(message = "Last name is required.")
        @Size(max = 50, message = "Last name cannot exceed 50 characters.")
        String lastName,

        @Email(message = "Invalid email format")
        @NotBlank(message = "Email is required.")
        @Size(max = 254, message = "Email cannot exceed 254 characters.")
        String email
) {
}
