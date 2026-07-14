package com.warehouse.system.dto.stock;

import com.warehouse.system.entity.MovementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "Recorded stock movement")
public record StockMovementResponse(
        @Schema(description = "Movement ID", example = "1") Long id,
        @Schema(description = "Stock record ID", example = "1") Long stockId,
        @Schema(description = "Movement type: IN or OUT", example = "IN") MovementType type,
        @Schema(description = "Moved quantity", example = "50") int quantity,
        @Schema(description = "Movement comment", example = "New shipment from supplier") String comment,
        @Schema(description = "Email of user who registered the movement", example = "admin@shop.com") String createdByEmail,
        @Schema(description = "Movement timestamp") LocalDateTime createdAt
) {}
