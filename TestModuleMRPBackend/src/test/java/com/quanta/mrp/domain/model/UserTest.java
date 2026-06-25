package com.quanta.mrp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    @DisplayName("Should create user successfully")
    void shouldCreateUserSuccessfully() {
        // When
        User user = User.create("test@example.com", "password123", "Test User");

        // Then
        assertThat(user.getId()).isNull();
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPassword()).isEqualTo("password123");
        assertThat(user.getName()).isEqualTo("Test User");
        assertThat(user.getRole()).isEqualTo("USER");
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should normalize email to lowercase and trim")
    void shouldNormalizeEmail() {
        // When
        User user = User.create("  TEST@EXAMPLE.COM  ", "password", "Name");

        // Then
        assertThat(user.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Should trim name")
    void shouldTrimName() {
        // When
        User user = User.create("test@example.com", "password", "  Test User  ");

        // Then
        assertThat(user.getName()).isEqualTo("Test User");
    }

    @Test
    @DisplayName("Should throw exception when email is null")
    void shouldThrowExceptionWhenEmailIsNull() {
        assertThatThrownBy(() -> User.create(null, "password", "Name"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email cannot be empty");
    }

    @Test
    @DisplayName("Should throw exception when email is blank")
    void shouldThrowExceptionWhenEmailIsBlank() {
        assertThatThrownBy(() -> User.create("   ", "password", "Name"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email cannot be empty");
    }

    @Test
    @DisplayName("Should throw exception when password is null")
    void shouldThrowExceptionWhenPasswordIsNull() {
        assertThatThrownBy(() -> User.create("test@example.com", null, "Name"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password cannot be empty");
    }

    @Test
    @DisplayName("Should throw exception when password is blank")
    void shouldThrowExceptionWhenPasswordIsBlank() {
        assertThatThrownBy(() -> User.create("test@example.com", "   ", "Name"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password cannot be empty");
    }

    @Test
    @DisplayName("Should throw exception when name is null")
    void shouldThrowExceptionWhenNameIsNull() {
        assertThatThrownBy(() -> User.create("test@example.com", "password", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Name cannot be empty");
    }

    @Test
    @DisplayName("Should throw exception when name is blank")
    void shouldThrowExceptionWhenNameIsBlank() {
        assertThatThrownBy(() -> User.create("test@example.com", "password", "   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Name cannot be empty");
    }

    @Test
    @DisplayName("Should reconstitute user with all fields")
    void shouldReconstituteUserWithAllFields() {
        // Given
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        LocalDateTime updatedAt = LocalDateTime.now();

        // When
        User user = User.reconstitute(1L, "test@example.com", "encoded", "Test User", 
                "ADMIN", createdAt, updatedAt);

        // Then
        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded");
        assertThat(user.getName()).isEqualTo("Test User");
        assertThat(user.getRole()).isEqualTo("ADMIN");
        assertThat(user.getCreatedAt()).isEqualTo(createdAt);
        assertThat(user.getUpdatedAt()).isEqualTo(updatedAt);
    }
}
