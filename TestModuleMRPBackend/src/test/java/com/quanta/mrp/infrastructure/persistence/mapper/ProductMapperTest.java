package com.quanta.mrp.infrastructure.persistence.mapper;

import com.quanta.mrp.domain.model.Product;
import com.quanta.mrp.infrastructure.persistence.entity.ProductEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ProductMapperTest {

    private static final Long USER_ID = 1L;
    private ProductMapper productMapper;

    @BeforeEach
    void setUp() {
        productMapper = new ProductMapper();
    }

    @Test
    @DisplayName("Should map Product to ProductEntity")
    void shouldMapProductToProductEntity() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Product product = Product.reconstitute(1L, "Test Product", USER_ID, null, now, now);

        // When
        ProductEntity entity = productMapper.toEntity(product);

        // Then
        assertThat(entity.getId()).isEqualTo(product.getId());
        assertThat(entity.getName()).isEqualTo(product.getName());
        assertThat(entity.getUserId()).isEqualTo(product.getUserId());
        assertThat(entity.getDeletedAt()).isNull();
        assertThat(entity.getCreatedAt()).isEqualTo(product.getCreatedAt());
    }

    @Test
    @DisplayName("Should map ProductEntity to Product")
    void shouldMapProductEntityToProduct() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        ProductEntity entity = new ProductEntity();
        entity.setId(1L);
        entity.setName("Test Product");
        entity.setUserId(USER_ID);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        // When
        Product product = productMapper.toDomain(entity);

        // Then
        assertThat(product.getId()).isEqualTo(entity.getId());
        assertThat(product.getName()).isEqualTo(entity.getName());
        assertThat(product.getUserId()).isEqualTo(entity.getUserId());
        assertThat(product.getCreatedAt()).isEqualTo(entity.getCreatedAt());
    }

    @Test
    @DisplayName("Should return null when mapping null Product")
    void shouldReturnNullWhenMappingNullProduct() {
        // When
        ProductEntity entity = productMapper.toEntity(null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    @DisplayName("Should return null when mapping null ProductEntity")
    void shouldReturnNullWhenMappingNullProductEntity() {
        // When
        Product product = productMapper.toDomain(null);

        // Then
        assertThat(product).isNull();
    }

    @Test
    @DisplayName("Should map Product with deletedAt to ProductEntity")
    void shouldMapProductWithDeletedAtToProductEntity() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deletedAt = now.minusHours(1);
        Product product = Product.reconstitute(1L, "Deleted Product", USER_ID, deletedAt, now, now);

        // When
        ProductEntity entity = productMapper.toEntity(product);

        // Then
        assertThat(entity.getDeletedAt()).isEqualTo(deletedAt);
    }

    @Test
    @DisplayName("Should map ProductEntity with deletedAt to Product")
    void shouldMapProductEntityWithDeletedAtToProduct() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deletedAt = now.minusHours(1);
        ProductEntity entity = new ProductEntity();
        entity.setId(1L);
        entity.setName("Deleted Product");
        entity.setUserId(USER_ID);
        entity.setDeletedAt(deletedAt);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        // When
        Product product = productMapper.toDomain(entity);

        // Then
        assertThat(product.getDeletedAt()).isEqualTo(deletedAt);
        assertThat(product.isDeleted()).isTrue();
    }
}
