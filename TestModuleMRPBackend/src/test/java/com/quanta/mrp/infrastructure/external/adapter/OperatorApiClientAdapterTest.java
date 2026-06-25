package com.quanta.mrp.infrastructure.external.adapter;

import com.quanta.mrp.domain.model.Operator;
import com.quanta.mrp.infrastructure.external.dto.ExternalUserDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class OperatorApiClientAdapterTest {

    @Test
    @DisplayName("Should create Operator from ExternalUserDto correctly")
    void shouldCreateOperatorFromExternalUserDto() {
        // Given
        ExternalUserDto dto = new ExternalUserDto(1L, "John Doe", "john@example.com", "123-456-7890");

        // When
        Operator operator = new Operator(dto.id(), dto.name(), dto.email(), dto.phone());

        // Then
        assertThat(operator.id()).isEqualTo(1L);
        assertThat(operator.name()).isEqualTo("John Doe");
        assertThat(operator.email()).isEqualTo("john@example.com");
        assertThat(operator.phone()).isEqualTo("123-456-7890");
    }

    @Test
    @DisplayName("Should map multiple ExternalUserDto to Operators")
    void shouldMapMultipleExternalUserDtoToOperators() {
        // Given
        ExternalUserDto dto1 = new ExternalUserDto(1L, "John Doe", "john@example.com", "123-456-7890");
        ExternalUserDto dto2 = new ExternalUserDto(2L, "Jane Smith", "jane@example.com", "098-765-4321");

        // When
        Flux<Operator> operators = Flux.just(dto1, dto2)
                .map(dto -> new Operator(dto.id(), dto.name(), dto.email(), dto.phone()));

        // Then
        StepVerifier.create(operators)
                .expectNextMatches(op -> op.name().equals("John Doe"))
                .expectNextMatches(op -> op.name().equals("Jane Smith"))
                .verifyComplete();
    }
}
