package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.ProductNotFoundException;
import com.quanta.mrp.domain.model.Product;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final Long USER_ID = 1L;

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    @DisplayName("Should create a product successfully using StepVerifier")
    void shouldCreateProductSuccessfully() {
        // Given
        String productName = "Zapato";
        Product savedProduct = Product.reconstitute(1L, productName, USER_ID, null, null, null);

        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(savedProduct));

        // When & Then
        StepVerifier.create(productService.createProduct(productName, USER_ID))
                .expectNextMatches(product -> {
                    assertThat(product.getId()).isEqualTo(1L);
                    assertThat(product.getName()).isEqualTo(productName);
                    assertThat(product.getUserId()).isEqualTo(USER_ID);
                    return true;
                })
                .verifyComplete();

        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should get product by ID successfully using StepVerifier")
    void shouldGetProductByIdSuccessfully() {
        // Given
        Long productId = 1L;
        Product product = Product.reconstitute(productId, "Zapato", USER_ID, null, null, null);

        when(productRepository.findByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(product));

        // When & Then
        StepVerifier.create(productService.getProductById(productId, USER_ID))
                .expectNextMatches(p -> p.getId().equals(productId))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product not found using StepVerifier")
    void shouldThrowWhenProductNotFound() {
        // Given
        Long productId = 999L;
        when(productRepository.findByIdAndUserId(productId, USER_ID)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(productService.getProductById(productId, USER_ID))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should get all products successfully using StepVerifier")
    void shouldGetAllProductsSuccessfully() {
        // Given
        Product product1 = Product.reconstitute(1L, "Zapato", USER_ID, null, null, null);
        Product product2 = Product.reconstitute(2L, "Bolso", USER_ID, null, null, null);

        when(productRepository.findAllByUserId(USER_ID)).thenReturn(Flux.just(product1, product2));

        // When & Then
        StepVerifier.create(productService.getAllProducts(USER_ID))
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should delete product successfully using StepVerifier")
    void shouldDeleteProductSuccessfully() {
        // Given
        Long productId = 1L;
        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(true));
        when(productRepository.deleteByIdAndUserId(productId, USER_ID)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(productService.deleteProduct(productId, USER_ID))
                .verifyComplete();

        verify(productRepository).deleteByIdAndUserId(productId, USER_ID);
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when deleting non-existent product using StepVerifier")
    void shouldThrowProductNotFoundExceptionWhenDeletingNonExistentProduct() {
        // Given
        Long productId = 999L;
        when(productRepository.existsByIdAndUserId(productId, USER_ID)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(productService.deleteProduct(productId, USER_ID))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Should return empty flux when user has no products")
    void shouldReturnEmptyFluxWhenUserHasNoProducts() {
        // Given
        when(productRepository.findAllByUserId(USER_ID)).thenReturn(Flux.empty());

        // When & Then
        StepVerifier.create(productService.getAllProducts(USER_ID))
                .verifyComplete();
    }
}
