package com.quanta.mrp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    private static final Long USER_ID = 1L;

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() {
        // When
        Product product = Product.create("Test Product", USER_ID);

        // Then
        assertThat(product.getId()).isNull();
        assertThat(product.getName()).isEqualTo("Test Product");
        assertThat(product.getUserId()).isEqualTo(USER_ID);
        assertThat(product.getCreatedAt()).isNotNull();
        assertThat(product.getBomItems()).isEmpty();
        assertThat(product.getDeletedAt()).isNull();
        assertThat(product.isDeleted()).isFalse();
    }

    @Test
    @DisplayName("Should throw exception when name is null")
    void shouldThrowExceptionWhenNameIsNull() {
        assertThatThrownBy(() -> Product.create(null, USER_ID))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Product name cannot be null");
    }

    @Test
    @DisplayName("Should throw exception when userId is null")
    void shouldThrowExceptionWhenUserIdIsNull() {
        assertThatThrownBy(() -> Product.create("Test Product", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("User ID cannot be null");
    }

    @Test
    @DisplayName("Should reconstitute product with all fields")
    void shouldReconstituteProductWithAllFields() {
        // Given
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        // When
        Product product = Product.reconstitute(1L, "Test Product", USER_ID, null, createdAt, updatedAt);

        // Then
        assertThat(product.getId()).isEqualTo(1L);
        assertThat(product.getName()).isEqualTo("Test Product");
        assertThat(product.getUserId()).isEqualTo(USER_ID);
        assertThat(product.getCreatedAt()).isEqualTo(createdAt);
        assertThat(product.getUpdatedAt()).isEqualTo(updatedAt);
        assertThat(product.getDeletedAt()).isNull();
    }

    @Test
    @DisplayName("Should reconstitute product with deletedAt")
    void shouldReconstituteProductWithDeletedAt() {
        // Given
        LocalDateTime deletedAt = LocalDateTime.now();
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        LocalDateTime updatedAt = LocalDateTime.now();

        // When
        Product product = Product.reconstitute(1L, "Test Product", USER_ID, deletedAt, createdAt, updatedAt);

        // Then
        assertThat(product.getDeletedAt()).isEqualTo(deletedAt);
        assertThat(product.isDeleted()).isTrue();
    }

    @Test
    @DisplayName("Should add BOM item to product")
    void shouldAddBomItemToProduct() {
        // Given
        Product product = Product.create("Test Product", USER_ID);
        BomItem bomItem = BomItem.create(1L, "Material", new java.math.BigDecimal("10"));

        // When
        Product updatedProduct = product.withBomItem(bomItem);

        // Then
        assertThat(updatedProduct.getBomItems()).hasSize(1);
    }

    @Test
    @DisplayName("Should update product name")
    void shouldUpdateProductName() {
        // Given
        Product product = Product.create("Original Name", USER_ID);

        // When
        Product updatedProduct = product.withName("New Name");

        // Then
        assertThat(updatedProduct.getName()).isEqualTo("New Name");
    }

    @Test
    @DisplayName("Should set product id")
    void shouldSetProductId() {
        // Given
        Product product = Product.create("Test Product", USER_ID);

        // When
        Product productWithId = product.withId(1L);

        // Then
        assertThat(productWithId.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should mark product as deleted")
    void shouldMarkProductAsDeleted() {
        // Given
        Product product = Product.create("Test Product", USER_ID);

        // When
        Product deletedProduct = product.markAsDeleted();

        // Then
        assertThat(deletedProduct.isDeleted()).isTrue();
        assertThat(deletedProduct.getDeletedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void shouldTestEqualsAndHashCode() {
        // Given
        Product product1 = Product.reconstitute(1L, "Product 1", USER_ID, null, null, null);
        Product product2 = Product.reconstitute(1L, "Product 2", USER_ID, null, null, null);
        Product product3 = Product.reconstitute(2L, "Product 1", USER_ID, null, null, null);

        // Then
        assertThat(product1).isEqualTo(product2);
        assertThat(product1).isNotEqualTo(product3);
        assertThat(product1.hashCode()).isEqualTo(product2.hashCode());
    }

    @Test
    @DisplayName("Should test toString")
    void shouldTestToString() {
        // Given
        Product product = Product.reconstitute(1L, "Test Product", USER_ID, null, null, null);

        // Then
        assertThat(product.toString()).contains("Product");
        assertThat(product.toString()).contains("1");
        assertThat(product.toString()).contains("Test Product");
    }
}
