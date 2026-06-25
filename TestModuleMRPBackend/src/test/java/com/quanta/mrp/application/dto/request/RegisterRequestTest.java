package com.quanta.mrp.application.dto.request;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterRequestTest {

    @Test
    @DisplayName("Should create RegisterRequest with all fields")
    void shouldCreateRegisterRequestWithAllFields() {
        // When
        RegisterRequest request = new RegisterRequest("test@example.com", "password123", "Test User");

        // Then
        assertThat(request.email()).isEqualTo("test@example.com");
        assertThat(request.password()).isEqualTo("password123");
        assertThat(request.name()).isEqualTo("Test User");
    }

    @Test
    @DisplayName("Should have correct record accessors")
    void shouldHaveCorrectRecordAccessors() {
        // Given
        RegisterRequest request = new RegisterRequest("user@test.com", "secret", "User Name");

        // Then
        assertThat(request.email()).isEqualTo("user@test.com");
        assertThat(request.password()).isEqualTo("secret");
        assertThat(request.name()).isEqualTo("User Name");
    }
}
