package com.quanta.mrp.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to create a new product")
public record CreateProductRequest(
    @Schema(description = "Product name", example = "Zapato")
    @NotBlank(message = "Product name is required")
    String name
) {
}
