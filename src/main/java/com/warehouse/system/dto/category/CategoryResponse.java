package com.warehouse.system.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Category information")
public record CategoryResponse(
        @Schema(description = "Category ID", example = "1") Long id,
        @Schema(description = "Category name", example = "Electronics") String name,
        @Schema(description = "Category description", example = "Electronic devices and accessories") String description
) {}
