package com.warehouse.system.dto.discount;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Discount campaign creation/update request")
public record DiscountRequest(
        @NotNull
        @Schema(description = "Product ID to apply discount to", example = "1") Long productId,
        @NotNull @DecimalMin("1") @DecimalMax("100")
        @Schema(description = "Discount percentage (1-100)", example = "20") Integer discountPercent,
        @NotNull
        @Schema(description = "Discount start date and time") LocalDateTime startDate,
        @NotNull
        @Schema(description = "Discount end date and time") LocalDateTime endDate
) {}
