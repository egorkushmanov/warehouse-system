package com.warehouse.system.dto.stock;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Stock level for a product in a warehouse")
public record StockResponse(
        @Schema(description = "Stock record ID", example = "1") Long id,
        @Schema(description = "Product ID", example = "1") Long productId,
        @Schema(description = "Product name", example = "Wireless Mouse") String productName,
        @Schema(description = "Warehouse ID", example = "1") Long warehouseId,
        @Schema(description = "Warehouse name", example = "Main Warehouse") String warehouseName,
        @Schema(description = "Current quantity in stock", example = "150") int quantity
) {}
