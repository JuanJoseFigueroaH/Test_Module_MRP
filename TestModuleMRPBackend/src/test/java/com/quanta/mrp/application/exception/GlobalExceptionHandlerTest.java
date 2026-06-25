package com.quanta.mrp.application.exception;

import com.quanta.mrp.domain.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private MockServerWebExchange exchange;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test").build();
        exchange = MockServerWebExchange.from(request);
    }

    @Test
    @DisplayName("Should handle ProductNotFoundException")
    void shouldHandleProductNotFoundException() {
        // Given
        ProductNotFoundException ex = new ProductNotFoundException(1L);

        // When & Then
        StepVerifier.create(exceptionHandler.handleProductNotFound(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(response.getBody()).isNotNull();
                    assertThat(response.getBody().status()).isEqualTo(404);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle BomItemNotFoundException")
    void shouldHandleBomItemNotFoundException() {
        // Given
        BomItemNotFoundException ex = new BomItemNotFoundException(1L);

        // When & Then
        StepVerifier.create(exceptionHandler.handleBomItemNotFound(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle InvalidQuantityException")
    void shouldHandleInvalidQuantityException() {
        // Given
        InvalidQuantityException ex = new InvalidQuantityException("Invalid quantity");

        // When & Then
        StepVerifier.create(exceptionHandler.handleInvalidQuantity(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle ExternalServiceException")
    void shouldHandleExternalServiceException() {
        // Given
        ExternalServiceException ex = new ExternalServiceException("Service unavailable");

        // When & Then
        StepVerifier.create(exceptionHandler.handleExternalServiceException(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle AuthenticationException")
    void shouldHandleAuthenticationException() {
        // Given
        AuthenticationException ex = new AuthenticationException("Invalid credentials");

        // When & Then
        StepVerifier.create(exceptionHandler.handleAuthenticationException(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle UserAlreadyExistsException")
    void shouldHandleUserAlreadyExistsException() {
        // Given
        UserAlreadyExistsException ex = new UserAlreadyExistsException("test@example.com");

        // When & Then
        StepVerifier.create(exceptionHandler.handleUserAlreadyExists(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle RuntimeException")
    void shouldHandleRuntimeException() {
        // Given
        RuntimeException ex = new RuntimeException("Unexpected error");

        // When & Then
        StepVerifier.create(exceptionHandler.handleRuntimeException(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should handle generic Exception")
    void shouldHandleGenericException() {
        // Given
        Exception ex = new Exception("Generic error");

        // When & Then
        StepVerifier.create(exceptionHandler.handleGenericException(ex, exchange))
                .expectNextMatches(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
                    return true;
                })
                .verifyComplete();
    }
}
