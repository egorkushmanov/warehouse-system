package com.warehouse.system.dto.warehouse;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Warehouse creation/update request")
public record WarehouseRequest(
        @NotBlank @Size(max = 150, message = "Name must not exceed 150 characters")
        @Schema(description = "Warehouse name", example = "Main Warehouse") String name,
        @NotBlank @Size(max = 300, message = "Address must not exceed 300 characters")
        @Schema(description = "Warehouse address", example = "123 Storage Ave, City") String address
) {}
