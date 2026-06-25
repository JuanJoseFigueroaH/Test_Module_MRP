package com.quanta.mrp.domain.model;

import java.math.BigDecimal;

public record MaterialRequirement(
    String material,
    BigDecimal required
) {
}
