package com.quanta.mrp.application.dto.response;

import com.quanta.mrp.domain.model.MaterialRequirement;

import java.math.BigDecimal;

public record MaterialRequirementResponse(
    String material,
    BigDecimal required
) {
    public static MaterialRequirementResponse fromDomain(MaterialRequirement materialRequirement) {
        return new MaterialRequirementResponse(
                materialRequirement.material(),
                materialRequirement.required()
        );
    }
}
