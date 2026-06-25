package com.quanta.mrp.application.dto.response;

import com.quanta.mrp.domain.model.ProductionCalculation;

import java.util.List;

public record ProductionCalculationResponse(
    String product,
    int quantity,
    List<MaterialRequirementResponse> materials
) {
    public static ProductionCalculationResponse fromDomain(ProductionCalculation calculation) {
        var materials = calculation.materials().stream()
                .map(MaterialRequirementResponse::fromDomain)
                .toList();
        
        return new ProductionCalculationResponse(
                calculation.product(),
                calculation.quantity(),
                materials
        );
    }
}
