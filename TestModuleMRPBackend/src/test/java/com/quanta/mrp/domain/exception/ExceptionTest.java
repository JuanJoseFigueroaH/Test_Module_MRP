package com.quanta.mrp.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionTest {

    @Test
    @DisplayName("Should create ProductNotFoundException with correct message")
    void shouldCreateProductNotFoundException() {
        // When
        ProductNotFoundException ex = new ProductNotFoundException(1L);

        // Then
        assertThat(ex.getMessage()).contains("1");
    }

    @Test
    @DisplayName("Should create BomItemNotFoundException with correct message")
    void shouldCreateBomItemNotFoundException() {
        // When
        BomItemNotFoundException ex = new BomItemNotFoundException(2L);

        // Then
        assertThat(ex.getMessage()).contains("2");
    }

    @Test
    @DisplayName("Should create InvalidQuantityException with correct message")
    void shouldCreateInvalidQuantityException() {
        // When
        InvalidQuantityException ex = new InvalidQuantityException("Quantity must be positive");

        // Then
        assertThat(ex.getMessage()).isEqualTo("Quantity must be positive");
    }

    @Test
    @DisplayName("Should create ExternalServiceException with correct message")
    void shouldCreateExternalServiceException() {
        // When
        ExternalServiceException ex = new ExternalServiceException("Service unavailable");

        // Then
        assertThat(ex.getMessage()).isEqualTo("Service unavailable");
    }

    @Test
    @DisplayName("Should create AuthenticationException with correct message")
    void shouldCreateAuthenticationException() {
        // When
        AuthenticationException ex = new AuthenticationException("Invalid credentials");

        // Then
        assertThat(ex.getMessage()).isEqualTo("Invalid credentials");
    }

    @Test
    @DisplayName("Should create UserAlreadyExistsException with correct message")
    void shouldCreateUserAlreadyExistsException() {
        // When
        UserAlreadyExistsException ex = new UserAlreadyExistsException("test@example.com");

        // Then
        assertThat(ex.getMessage()).contains("test@example.com");
    }

    @Test
    @DisplayName("Should create DomainException with correct message")
    void shouldCreateDomainException() {
        // When
        DomainException ex = new DomainException("Domain error occurred");

        // Then
        assertThat(ex.getMessage()).isEqualTo("Domain error occurred");
    }
}
