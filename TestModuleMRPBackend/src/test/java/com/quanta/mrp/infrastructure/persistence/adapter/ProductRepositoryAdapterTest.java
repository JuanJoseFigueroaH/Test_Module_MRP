package com.quanta.mrp.infrastructure.persistence.adapter;

import com.quanta.mrp.domain.model.Product;
import com.quanta.mrp.infrastructure.persistence.entity.ProductEntity;
import com.quanta.mrp.infrastructure.persistence.mapper.ProductMapper;
import com.quanta.mrp.infrastructure.persistence.repository.R2dbcProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryAdapterTest {

    private static final Long USER_ID = 1L;

    @Mock
    private R2dbcProductRepository r2dbcProductRepository;

    @Mock
    private ProductMapper productMapper;

    private ProductRepositoryAdapter productRepositoryAdapter;

    @BeforeEach
    void setUp() {
        productRepositoryAdapter = new ProductRepositoryAdapter(r2dbcProductRepository, productMapper);
    }

    @Test
    @DisplayName("Should save product successfully using StepVerifier")
    void shouldSaveProductSuccessfully() {
        // Given
        Product product = Product.create("Test Product", USER_ID);
        ProductEntity entity = new ProductEntity();
        entity.setId(1L);
        entity.setName("Test Product");
        entity.setUserId(USER_ID);
        entity.setCreatedAt(LocalDateTime.now());
        
        Product savedProduct = Product.reconstitute(1L, "Test Product", USER_ID, null, LocalDateTime.now(), LocalDateTime.now());

        when(productMapper.toEntity(any(Product.class))).thenReturn(entity);
        when(r2dbcProductRepository.save(any(ProductEntity.class))).thenReturn(Mono.just(entity));
        when(productMapper.toDomain(any(ProductEntity.class))).thenReturn(savedProduct);

        // When & Then
        StepVerifier.create(productRepositoryAdapter.save(product))
                .expectNextMatches(p -> p.getId() != null && p.getName().equals("Test Product"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find product by id using StepVerifier")
    void shouldFindProductById() {
        // Given
        Long productId = 1L;
        ProductEntity entity = new ProductEntity();
        entity.setId(productId);
        entity.setName("Test Product");
        entity.setUserId(USER_ID);
        
        Product product = Product.reconstitute(productId, "Test Product", USER_ID, null, LocalDateTime.now(), LocalDateTime.now());

        when(r2dbcProductRepository.findById(productId)).thenReturn(Mono.just(entity));
        when(productMapper.toDomain(entity)).thenReturn(product);

        // When & Then
        StepVerifier.create(productRepositoryAdapter.findById(productId))
                .expectNextMatches(p -> p.getId().equals(productId))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find product by id and userId using StepVerifier")
    void shouldFindProductByIdAndUserId() {
        // Given
        Long productId = 1L;
        ProductEntity entity = new ProductEntity();
        entity.setId(productId);
        entity.setName("Test Product");
        entity.setUserId(USER_ID);
        
        Product product = Product.reconstitute(productId, "Test Product", USER_ID, null, LocalDateTime.now(), LocalDateTime.now());

        when(r2dbcProductRepository.findByIdAndUserIdAndDeletedAtIsNull(productId, USER_ID)).thenReturn(Mono.just(entity));
        when(productMapper.toDomain(entity)).thenReturn(product);

        // When & Then
        StepVerifier.create(productRepositoryAdapter.findByIdAndUserId(productId, USER_ID))
                .expectNextMatches(p -> p.getId().equals(productId) && p.getUserId().equals(USER_ID))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return empty when product not found using StepVerifier")
    void shouldReturnEmptyWhenProductNotFound() {
        // Given
        Long productId = 999L;
        when(r2dbcProductRepository.findById(productId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(productRepositoryAdapter.findById(productId))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find all products by userId using StepVerifier")
    void shouldFindAllProductsByUserId() {
        // Given
        ProductEntity entity1 = new ProductEntity();
        entity1.setId(1L);
        entity1.setName("Product 1");
        entity1.setUserId(USER_ID);
        
        ProductEntity entity2 = new ProductEntity();
        entity2.setId(2L);
        entity2.setName("Product 2");
        entity2.setUserId(USER_ID);

        Product product1 = Product.reconstitute(1L, "Product 1", USER_ID, null, LocalDateTime.now(), LocalDateTime.now());
        Product product2 = Product.reconstitute(2L, "Product 2", USER_ID, null, LocalDateTime.now(), LocalDateTime.now());

        when(r2dbcProductRepository.findByUserIdAndDeletedAtIsNull(USER_ID)).thenReturn(Flux.just(entity1, entity2));
        when(productMapper.toDomain(entity1)).thenReturn(product1);
        when(productMapper.toDomain(entity2)).thenReturn(product2);

        // When & Then
        StepVerifier.create(productRepositoryAdapter.findAllByUserId(USER_ID))
                .expectNext(product1)
                .expectNext(product2)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should delete product by id using StepVerifier")
    void shouldDeleteProductById() {
        // Given
        Long productId = 1L;
        when(r2dbcProductRepository.deleteById(productId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(productRepositoryAdapter.deleteById(productId))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should soft delete product by id and userId using StepVerifier")
    void shouldSoftDeleteProductByIdAndUserId() {
        // Given
        Long productId = 1L;
        ProductEntity entity = new ProductEntity();
        entity.setId(productId);
        entity.setName("Test Product");
        entity.setUserId(USER_ID);

        when(r2dbcProductRepository.findByIdAndUserIdAndDeletedAtIsNull(productId, USER_ID)).thenReturn(Mono.just(entity));
        when(r2dbcProductRepository.save(any(ProductEntity.class))).thenReturn(Mono.just(entity));

        // When & Then
        StepVerifier.create(productRepositoryAdapter.deleteByIdAndUserId(productId, USER_ID))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should check if product exists using StepVerifier")
    void shouldCheckIfProductExists() {
        // Given
        Long productId = 1L;
        when(r2dbcProductRepository.existsById(productId)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(productRepositoryAdapter.existsById(productId))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should check if product exists by id and userId using StepVerifier")
    void shouldCheckIfProductExistsByIdAndUserId() {
        // Given
        Long productId = 1L;
        when(r2dbcProductRepository.existsByIdAndUserIdAndDeletedAtIsNull(productId, USER_ID)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(productRepositoryAdapter.existsByIdAndUserId(productId, USER_ID))
                .expectNext(true)
                .verifyComplete();
    }
}
