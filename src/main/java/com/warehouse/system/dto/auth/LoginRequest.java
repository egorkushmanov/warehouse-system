package com.warehouse.system.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login credentials")
public record LoginRequest(
        @NotBlank @Email
        @Schema(description = "User email", example = "user@shop.com") String email,
        @NotBlank
        @Schema(description = "User password", example = "password123") String password
) {}
