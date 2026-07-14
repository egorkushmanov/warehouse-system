package com.warehouse.system.dto.reservation;

import com.warehouse.system.entity.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@Schema(description = "Reservation information")
public record ReservationResponse(
        @Schema(description = "Reservation ID", example = "1") Long id,
        @Schema(description = "User ID who made the reservation", example = "1") Long userId,
        @Schema(description = "Product ID", example = "1") Long productId,
        @Schema(description = "Warehouse ID", example = "1") Long warehouseId,
        @Schema(description = "Reserved quantity", example = "5") int quantity,
        @Schema(description = "Reservation status", example = "PENDING") ReservationStatus status,
        @Schema(description = "Reservation expiration time") LocalDateTime expiresAt,
        @Schema(description = "Unit price at time of reservation", example = "29.99") BigDecimal unitPrice,
        @Schema(description = "Total price (quantity * unitPrice)", example = "149.95") BigDecimal totalPrice
) {}
