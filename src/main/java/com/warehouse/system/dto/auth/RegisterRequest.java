package com.warehouse.system.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Registration request payload")
public record RegisterRequest(
        @NotBlank @Email
        @Schema(description = "User email", example = "user@shop.com") String email,
        @NotBlank @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
        @Schema(description = "User password (6-100 chars)", example = "password123") String password,
        @NotBlank @Size(max = 150, message = "Full name must not exceed 150 characters")
        @Schema(description = "User full name", example = "John Doe") String fullName
) {}
