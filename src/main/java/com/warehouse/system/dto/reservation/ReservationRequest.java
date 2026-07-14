package com.warehouse.system.dto.reservation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;

@Schema(description = "Product reservation request")
public record ReservationRequest(
        @Positive
        @Schema(description = "Product ID to reserve", example = "1") Long productId,
        @Positive
        @Schema(description = "Warehouse ID from which to reserve", example = "1") Long warehouseId,
        @Positive
        @Schema(description = "Quantity to reserve", example = "5") int quantity
) {}
