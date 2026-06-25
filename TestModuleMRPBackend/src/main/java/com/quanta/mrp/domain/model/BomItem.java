package com.quanta.mrp.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public final class BomItem {
    
    private final Long id;
    private final Long productId;
    private final String material;
    private final BigDecimal quantity;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private BomItem(Long id, Long productId, String material, BigDecimal quantity,
                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.productId = Objects.requireNonNull(productId, "Product ID cannot be null");
        this.material = Objects.requireNonNull(material, "Material cannot be null");
        this.quantity = Objects.requireNonNull(quantity, "Quantity cannot be null");
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static BomItem create(Long productId, String material, BigDecimal quantity) {
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        return new BomItem(null, productId, material, quantity, LocalDateTime.now(), LocalDateTime.now());
    }

    public static BomItem reconstitute(Long id, Long productId, String material, BigDecimal quantity,
                                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new BomItem(id, productId, material, quantity, createdAt, updatedAt);
    }

    public BomItem withId(Long id) {
        return new BomItem(id, this.productId, this.material, this.quantity, this.createdAt, this.updatedAt);
    }

    public BomItem withQuantity(BigDecimal quantity) {
        return new BomItem(this.id, this.productId, this.material, quantity, this.createdAt, LocalDateTime.now());
    }

    public BigDecimal calculateRequired(int productionQuantity) {
        if (productionQuantity <= 0) {
            throw new IllegalArgumentException("Production quantity must be positive");
        }
        return this.quantity.multiply(BigDecimal.valueOf(productionQuantity));
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public String getMaterial() {
        return material;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BomItem bomItem = (BomItem) o;
        return Objects.equals(id, bomItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "BomItem{id=%d, productId=%d, material='%s', quantity=%s}"
                .formatted(id, productId, material, quantity);
    }
}
