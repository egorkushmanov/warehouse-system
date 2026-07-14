package com.warehouse.system.dto.warehouse;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Warehouse information")
public record WarehouseResponse(
        @Schema(description = "Warehouse ID", example = "1") Long id,
        @Schema(description = "Warehouse name", example = "Main Warehouse") String name,
        @Schema(description = "Warehouse address", example = "123 Storage Ave, City") String address
) {}
