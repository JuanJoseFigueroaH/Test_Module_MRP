package com.quanta.mrp.application.dto.request;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRequestTest {

    @Test
    @DisplayName("Should create LoginRequest with all fields")
    void shouldCreateLoginRequestWithAllFields() {
        // When
        LoginRequest request = new LoginRequest("test@example.com", "password123");

        // Then
        assertThat(request.email()).isEqualTo("test@example.com");
        assertThat(request.password()).isEqualTo("password123");
    }

    @Test
    @DisplayName("Should have correct record accessors")
    void shouldHaveCorrectRecordAccessors() {
        // Given
        LoginRequest request = new LoginRequest("user@test.com", "secret");

        // Then
        assertThat(request.email()).isEqualTo("user@test.com");
        assertThat(request.password()).isEqualTo("secret");
    }
}
