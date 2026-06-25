package com.quanta.mrp.application.dto.response;

import com.quanta.mrp.domain.model.BomItem;

import java.math.BigDecimal;

public record BomItemResponse(
    Long id,
    Long productId,
    String material,
    BigDecimal quantity
) {
    public static BomItemResponse fromDomain(BomItem bomItem) {
        return new BomItemResponse(
                bomItem.getId(),
                bomItem.getProductId(),
                bomItem.getMaterial(),
                bomItem.getQuantity()
        );
    }
}
