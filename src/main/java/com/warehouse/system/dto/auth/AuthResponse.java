package com.warehouse.system.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Authentication response with JWT token")
public record AuthResponse(
        @Schema(description = "JWT bearer token", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyQHNob3AuY29tIn0.xxx") String token,
        @Schema(description = "User email", example = "user@shop.com") String email,
        @Schema(description = "User role", example = "USER") String role
) {}
