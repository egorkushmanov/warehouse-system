package com.warehouse.system.dto.stock;

import com.warehouse.system.entity.MovementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Stock movement registration request")
public record StockMovementRequest(
        @NotNull @Positive(message = "Product ID must be positive")
        @Schema(description = "Product ID", example = "1") Long productId,
        @NotNull @Positive(message = "Warehouse ID must be positive")
        @Schema(description = "Warehouse ID", example = "1") Long warehouseId,
        @NotNull
        @Schema(description = "Movement type: IN or OUT", example = "IN") MovementType type,
        @Positive(message = "Quantity must be greater than zero")
        @Schema(description = "Quantity to move", example = "50") int quantity,
        @Size(max = 500, message = "Comment must not exceed 500 characters")
        @Schema(description = "Optional comment", example = "New shipment from supplier") String comment
) {}
