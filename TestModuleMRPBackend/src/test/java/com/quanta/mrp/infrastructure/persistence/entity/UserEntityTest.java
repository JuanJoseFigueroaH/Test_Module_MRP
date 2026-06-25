package com.quanta.mrp.infrastructure.persistence.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserEntityTest {

    @Test
    @DisplayName("Should create UserEntity with constructor")
    void shouldCreateUserEntityWithConstructor() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        UserEntity entity = new UserEntity(1L, "test@example.com", "password", "Test User", "USER", now, now);

        // Then
        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getEmail()).isEqualTo("test@example.com");
        assertThat(entity.getPassword()).isEqualTo("password");
        assertThat(entity.getName()).isEqualTo("Test User");
        assertThat(entity.getRole()).isEqualTo("USER");
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Should create UserEntity with setters")
    void shouldCreateUserEntityWithSetters() {
        // Given
        UserEntity entity = new UserEntity();
        LocalDateTime now = LocalDateTime.now();

        // When
        entity.setId(2L);
        entity.setEmail("user@test.com");
        entity.setPassword("secret");
        entity.setName("User Name");
        entity.setRole("ADMIN");
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        // Then
        assertThat(entity.getId()).isEqualTo(2L);
        assertThat(entity.getEmail()).isEqualTo("user@test.com");
        assertThat(entity.getPassword()).isEqualTo("secret");
        assertThat(entity.getName()).isEqualTo("User Name");
        assertThat(entity.getRole()).isEqualTo("ADMIN");
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getUpdatedAt()).isEqualTo(now);
    }
}
