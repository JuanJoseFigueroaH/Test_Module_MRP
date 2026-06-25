package com.quanta.mrp.domain.model;

import java.util.List;

public record ProductionCalculation(
    String product,
    int quantity,
    List<MaterialRequirement> materials
) {
}
