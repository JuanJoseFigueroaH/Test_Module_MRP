package com.quanta.mrp.application.dto.response;

import com.quanta.mrp.domain.model.Operator;

public record OperatorResponse(
    Long id,
    String name,
    String email,
    String phone
) {
    public static OperatorResponse fromDomain(Operator operator) {
        return new OperatorResponse(
                operator.id(),
                operator.name(),
                operator.email(),
                operator.phone()
        );
    }
}
