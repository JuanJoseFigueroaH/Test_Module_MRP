package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.ProductNotFoundException;
import com.quanta.mrp.domain.model.BomItem;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BomServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private BomItemRepository bomItemRepository;

    @Mock
    private ProductRepository productRepository;

    private BomService bomService;

    @BeforeEach
    void setUp() {
        bomService = new BomService(bomItemRepository, productRepository);
    }

    @Test
    @DisplayName("Should add material to product successfully using StepVerifier")
    void shouldAddMaterialToProductSuccessfully() {
        // Given
        Long productId = 1L;
        String material = "Cuero";
        BigDecimal quantity = new BigDecimal("2");
        
        BomItem savedBomItem = BomItem.reconstitute(1L, productId, material, quantity, null, null);

        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(true));
        when(bomItemRepository.save(any(BomItem.class))).thenReturn(Mono.just(savedBomItem));

        // When & Then
        StepVerifier.create(bomService.addMaterialToProduct(productId, material, quantity, USER_ID))
                .expectNextMatches(result -> {
                    assertThat(result.getMaterial()).isEqualTo(material);
                    assertThat(result.getQuantity()).isEqualByComparingTo(quantity);
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when adding material to non-existent product using StepVerifier")
    void shouldThrowProductNotFoundExceptionWhenAddingMaterialToNonExistentProduct() {
        // Given
        Long productId = 999L;
        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(bomService.addMaterialToProduct(productId, "Cuero", new BigDecimal("2"), USER_ID))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should get BOM items by product ID successfully using StepVerifier")
    void shouldGetBomItemsByProductIdSuccessfully() {
        // Given
        Long productId = 1L;
        BomItem item1 = BomItem.reconstitute(1L, productId, "Cuero", new BigDecimal("2"), null, null);
        BomItem item2 = BomItem.reconstitute(2L, productId, "Suela", new BigDecimal("1"), null, null);

        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(true));
        when(bomItemRepository.findByProductId(productId)).thenReturn(Flux.just(item1, item2));

        // When & Then
        StepVerifier.create(bomService.getBomItemsByProductId(productId, USER_ID))
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when getting BOM items for non-existent product using StepVerifier")
    void shouldThrowProductNotFoundExceptionWhenGettingBomItemsForNonExistentProduct() {
        // Given
        Long productId = 999L;
        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(bomService.getBomItemsByProductId(productId, USER_ID))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should delete BOM item successfully using StepVerifier")
    void shouldDeleteBomItemSuccessfully() {
        // Given
        Long bomItemId = 1L;
        Long productId = 1L;
        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(true));
        when(bomItemRepository.deleteById(bomItemId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(bomService.deleteBomItem(bomItemId, productId, USER_ID))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when deleting BOM item for non-existent product")
    void shouldThrowProductNotFoundExceptionWhenDeletingBomItemForNonExistentProduct() {
        // Given
        Long bomItemId = 1L;
        Long productId = 999L;
        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(bomService.deleteBomItem(bomItemId, productId, USER_ID))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should return empty flux when product has no BOM items")
    void shouldReturnEmptyFluxWhenProductHasNoBomItems() {
        // Given
        Long productId = 1L;
        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(true));
        when(bomItemRepository.findByProductId(productId)).thenReturn(Flux.empty());

        // When & Then
        StepVerifier.create(bomService.getBomItemsByProductId(productId, USER_ID))
                .verifyComplete();
    }
}
