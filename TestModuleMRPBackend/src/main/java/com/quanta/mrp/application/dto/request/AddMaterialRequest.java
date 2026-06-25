package com.quanta.mrp.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Request to add a material to a product's BOM")
public record AddMaterialRequest(
    @Schema(description = "Material name", example = "Cuero")
    @NotBlank(message = "Material name is required")
    String material,
    
    @Schema(description = "Quantity per unit", example = "2.0")
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    BigDecimal quantity
) {
}
