package com.quanta.mrp.domain.model;

public record Operator(
    Long id,
    String name,
    String email,
    String phone
) {
}
