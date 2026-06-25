package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.model.Operator;
import com.quanta.mrp.domain.port.out.OperatorApiClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperatorServiceTest {

    @Mock
    private OperatorApiClient operatorApiClient;

    private OperatorService operatorService;

    @BeforeEach
    void setUp() {
        operatorService = new OperatorService(operatorApiClient);
    }

    @Test
    @DisplayName("Should get all operators successfully using StepVerifier")
    void shouldGetAllOperatorsSuccessfully() {
        // Given
        Operator operator1 = new Operator(1L, "John Doe", "john@example.com", "123-456-7890");
        Operator operator2 = new Operator(2L, "Jane Smith", "jane@example.com", "098-765-4321");

        when(operatorApiClient.fetchAllOperators()).thenReturn(Flux.just(operator1, operator2));

        // When & Then
        StepVerifier.create(operatorService.getAllOperators())
                .expectNext(operator1)
                .expectNext(operator2)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return empty flux when no operators using StepVerifier")
    void shouldReturnEmptyFluxWhenNoOperators() {
        // Given
        when(operatorApiClient.fetchAllOperators()).thenReturn(Flux.empty());

        // When & Then
        StepVerifier.create(operatorService.getAllOperators())
                .verifyComplete();
    }

    @Test
    @DisplayName("Should propagate error from API client using StepVerifier")
    void shouldPropagateErrorFromApiClient() {
        // Given
        RuntimeException apiError = new RuntimeException("API Error");
        when(operatorApiClient.fetchAllOperators()).thenReturn(Flux.error(apiError));

        // When & Then
        StepVerifier.create(operatorService.getAllOperators())
                .expectError(RuntimeException.class)
                .verify();
    }
}
