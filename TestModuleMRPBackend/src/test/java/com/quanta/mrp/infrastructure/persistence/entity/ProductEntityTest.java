package com.quanta.mrp.infrastructure.persistence.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ProductEntityTest {

    private static final Long USER_ID = 1L;

    @Test
    @DisplayName("Should create ProductEntity with setters")
    void shouldCreateProductEntityWithSetters() {
        // Given
        ProductEntity entity = new ProductEntity();
        LocalDateTime now = LocalDateTime.now();

        // When
        entity.setId(1L);
        entity.setName("Test Product");
        entity.setUserId(USER_ID);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        // Then
        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getName()).isEqualTo("Test Product");
        assertThat(entity.getUserId()).isEqualTo(USER_ID);
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Should have correct getters")
    void shouldHaveCorrectGetters() {
        // Given
        ProductEntity entity = new ProductEntity();
        entity.setId(2L);
        entity.setName("Another Product");
        entity.setUserId(USER_ID);

        // Then
        assertThat(entity.getId()).isEqualTo(2L);
        assertThat(entity.getName()).isEqualTo("Another Product");
        assertThat(entity.getUserId()).isEqualTo(USER_ID);
    }

    @Test
    @DisplayName("Should create ProductEntity with constructor")
    void shouldCreateProductEntityWithConstructor() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deletedAt = null;

        // When
        ProductEntity entity = new ProductEntity(1L, "Test Product", USER_ID, deletedAt, now, now);

        // Then
        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getName()).isEqualTo("Test Product");
        assertThat(entity.getUserId()).isEqualTo(USER_ID);
        assertThat(entity.getDeletedAt()).isNull();
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Should set and get deletedAt")
    void shouldSetAndGetDeletedAt() {
        // Given
        ProductEntity entity = new ProductEntity();
        LocalDateTime deletedAt = LocalDateTime.now();

        // When
        entity.setDeletedAt(deletedAt);

        // Then
        assertThat(entity.getDeletedAt()).isEqualTo(deletedAt);
    }
}
