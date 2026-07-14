package com.warehouse.system.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Product creation/update request")
public record ProductRequest(
        @NotBlank @Size(max = 64, message = "SKU must not exceed 64 characters")
        @Schema(description = "Unique product SKU", example = "SKU-001") String sku,
        @NotBlank @Size(max = 200, message = "Name must not exceed 200 characters")
        @Schema(description = "Product name", example = "Wireless Mouse") String name,
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        @Schema(description = "Product description", example = "Ergonomic wireless mouse with USB receiver") String description,
        @NotNull @DecimalMin(value = "0.0", inclusive = true, message = "Price must not be negative")
        @Schema(description = "Base price", example = "29.99") BigDecimal price,
        @NotNull @Positive(message = "Category ID must be positive")
        @Schema(description = "Category ID", example = "1") Long categoryId
) {}
