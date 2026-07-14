package com.warehouse.system.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Role update request")
public record UpdateRoleRequest(
        @NotBlank
        @Schema(description = "New role name", example = "MANAGER") String role
) {}
