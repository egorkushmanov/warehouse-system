package com.warehouse.system.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@Schema(description = "Product information with pricing")
public record ProductResponse(
        @Schema(description = "Product ID", example = "1") Long id,
        @Schema(description = "Product SKU", example = "SKU-001") String sku,
        @Schema(description = "Product name", example = "Wireless Mouse") String name,
        @Schema(description = "Product description", example = "Ergonomic wireless mouse") String description,
        @Schema(description = "Original price before discount", example = "29.99") BigDecimal basePrice,
        @Schema(description = "Current price after applying active discount", example = "23.99") BigDecimal currentPrice,
        @Schema(description = "Active discount percentage (null if no discount)", example = "20", nullable = true) Integer discountPercent,
        @Schema(description = "Category ID", example = "1") Long categoryId,
        @Schema(description = "Category name", example = "Electronics") String categoryName,
        @Schema(description = "Product creation timestamp") LocalDateTime createdAt
) {}
