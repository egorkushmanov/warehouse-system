package com.warehouse.system.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "User information")
public record UserResponse(
        @Schema(description = "User ID", example = "1") Long id,
        @Schema(description = "User email", example = "user@shop.com") String email,
        @Schema(description = "User full name", example = "John Doe") String fullName,
        @Schema(description = "User role", example = "USER") String role,
        @Schema(description = "Whether the account is enabled", example = "true") boolean enabled,
        @Schema(description = "Account creation timestamp") LocalDateTime createdAt
) {}
