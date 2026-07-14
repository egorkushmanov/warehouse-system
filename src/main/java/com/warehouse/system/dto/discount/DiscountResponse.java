package com.warehouse.system.dto.discount;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "Discount campaign information")
public record DiscountResponse(
        @Schema(description = "Discount ID", example = "1") Long id,
        @Schema(description = "Product ID", example = "1") Long productId,
        @Schema(description = "Product name", example = "Wireless Mouse") String productName,
        @Schema(description = "Discount percentage", example = "20") Integer discountPercent,
        @Schema(description = "Discount start date and time") LocalDateTime startDate,
        @Schema(description = "Discount end date and time") LocalDateTime endDate
) {}
