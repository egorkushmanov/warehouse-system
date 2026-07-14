package com.warehouse.system.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Category creation/update request")
public record CategoryRequest(
        @NotBlank @Size(max = 120)
        @Schema(description = "Category name", example = "Electronics") String name,
        @Size(max = 500)
        @Schema(description = "Category description", example = "Electronic devices and accessories") String description
) {}
