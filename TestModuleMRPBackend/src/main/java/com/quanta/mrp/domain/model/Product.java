package com.quanta.mrp.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Product {
    
    private final Long id;
    private final String name;
    private final Long userId;
    private final List<BomItem> bomItems;
    private final LocalDateTime deletedAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Product(Long id, String name, Long userId, List<BomItem> bomItems, 
                    LocalDateTime deletedAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Product name cannot be null");
        this.userId = Objects.requireNonNull(userId, "User ID cannot be null");
        this.bomItems = bomItems != null ? List.copyOf(bomItems) : List.of();
        this.deletedAt = deletedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Product create(String name, Long userId) {
        return new Product(null, name, userId, List.of(), null, LocalDateTime.now(), LocalDateTime.now());
    }

    public static Product reconstitute(Long id, String name, Long userId, LocalDateTime deletedAt, 
                                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Product(id, name, userId, List.of(), deletedAt, createdAt, updatedAt);
    }

    public static Product reconstituteWithBom(Long id, String name, Long userId, List<BomItem> bomItems,
                                               LocalDateTime deletedAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Product(id, name, userId, bomItems, deletedAt, createdAt, updatedAt);
    }

    public Product withId(Long id) {
        return new Product(id, this.name, this.userId, this.bomItems, this.deletedAt, this.createdAt, this.updatedAt);
    }

    public Product withBomItem(BomItem item) {
        var newItems = new ArrayList<>(this.bomItems);
        newItems.add(item);
        return new Product(this.id, this.name, this.userId, newItems, this.deletedAt, this.createdAt, LocalDateTime.now());
    }

    public Product withName(String name) {
        return new Product(this.id, name, this.userId, this.bomItems, this.deletedAt, this.createdAt, LocalDateTime.now());
    }

    public Product markAsDeleted() {
        return new Product(this.id, this.name, this.userId, this.bomItems, LocalDateTime.now(), this.createdAt, LocalDateTime.now());
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getUserId() {
        return userId;
    }

    public List<BomItem> getBomItems() {
        return bomItems;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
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
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{id=%d, name='%s', bomItems=%d}".formatted(id, name, bomItems.size());
    }
}
