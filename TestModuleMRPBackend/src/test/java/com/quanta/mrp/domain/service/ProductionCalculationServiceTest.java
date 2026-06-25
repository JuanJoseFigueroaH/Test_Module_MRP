package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.InvalidQuantityException;
import com.quanta.mrp.domain.exception.ProductNotFoundException;
import com.quanta.mrp.domain.model.BomItem;
import com.quanta.mrp.domain.model.Product;
import com.quanta.mrp.domain.port.out.BomItemRepository;
import com.quanta.mrp.domain.port.out.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionCalculationServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BomItemRepository bomItemRepository;

    private ProductionCalculationService productionCalculationService;

    @BeforeEach
    void setUp() {
        productionCalculationService = new ProductionCalculationService(productRepository, bomItemRepository);
    }

    @Test
    @DisplayName("Should calculate materials for production correctly using StepVerifier")
    void shouldCalculateMaterialsForProduction() {
        // Given
        Long productId = 1L;
        int quantity = 100;
        
        Product product = Product.reconstitute(productId, "Zapato", USER_ID, null, null, null);
        
        BomItem cuero = BomItem.reconstitute(1L, productId, "Cuero", new BigDecimal("2"), null, null);
        BomItem suela = BomItem.reconstitute(2L, productId, "Suela", new BigDecimal("1"), null, null);
        BomItem cordones = BomItem.reconstitute(3L, productId, "Cordones", new BigDecimal("1"), null, null);

        when(productRepository.findByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(product));
        when(bomItemRepository.findByProductId(productId)).thenReturn(Flux.just(cuero, suela, cordones));

        // When & Then
        StepVerifier.create(productionCalculationService.calculateMaterialsForProduction(productId, quantity, USER_ID))
                .expectNextMatches(result -> {
                    assertThat(result.product()).isEqualTo("Zapato");
                    assertThat(result.quantity()).isEqualTo(100);
                    assertThat(result.materials()).hasSize(3);
                    
                    var cueroReq = result.materials().stream()
                            .filter(m -> "Cuero".equals(m.material()))
                            .findFirst()
                            .orElse(null);
                    assertThat(cueroReq).isNotNull();
                    assertThat(cueroReq.required()).isEqualByComparingTo(new BigDecimal("200"));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product does not exist using StepVerifier")
    void shouldThrowProductNotFoundExceptionWhenProductDoesNotExist() {
        // Given
        Long productId = 999L;
        when(productRepository.findByIdAndUserId(productId, USER_ID)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(productionCalculationService.calculateMaterialsForProduction(productId, 100, USER_ID))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should throw InvalidQuantityException when quantity is zero using StepVerifier")
    void shouldThrowInvalidQuantityExceptionWhenQuantityIsZero() {
        // When & Then
        StepVerifier.create(productionCalculationService.calculateMaterialsForProduction(1L, 0, USER_ID))
                .expectError(InvalidQuantityException.class)
                .verify();
    }

    @Test
    @DisplayName("Should throw InvalidQuantityException when quantity is negative using StepVerifier")
    void shouldThrowInvalidQuantityExceptionWhenQuantityIsNegative() {
        // When & Then
        StepVerifier.create(productionCalculationService.calculateMaterialsForProduction(1L, -5, USER_ID))
                .expectError(InvalidQuantityException.class)
                .verify();
    }

    @Test
    @DisplayName("Should return empty materials list when product has no BOM items using StepVerifier")
    void shouldReturnEmptyMaterialsListWhenProductHasNoBomItems() {
        // Given
        Long productId = 1L;
        Product product = Product.reconstitute(productId, "Empty Product", USER_ID, null, null, null);

        when(productRepository.findByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(product));
        when(bomItemRepository.findByProductId(productId)).thenReturn(Flux.empty());

        // When & Then
        StepVerifier.create(productionCalculationService.calculateMaterialsForProduction(productId, 50, USER_ID))
                .expectNextMatches(result -> {
                    assertThat(result.product()).isEqualTo("Empty Product");
                    assertThat(result.quantity()).isEqualTo(50);
                    assertThat(result.materials()).isEmpty();
                    return true;
                })
                .verifyComplete();
    }
}
