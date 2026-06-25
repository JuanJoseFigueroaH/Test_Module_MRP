package com.quanta.mrp.infrastructure.persistence.adapter;

import com.quanta.mrp.domain.model.BomItem;
import com.quanta.mrp.infrastructure.persistence.entity.BomItemEntity;
import com.quanta.mrp.infrastructure.persistence.mapper.BomItemMapper;
import com.quanta.mrp.infrastructure.persistence.repository.R2dbcBomItemRepository;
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
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BomItemRepositoryAdapterTest {

    @Mock
    private R2dbcBomItemRepository r2dbcBomItemRepository;

    @Mock
    private BomItemMapper bomItemMapper;

    private BomItemRepositoryAdapter bomItemRepositoryAdapter;

    @BeforeEach
    void setUp() {
        bomItemRepositoryAdapter = new BomItemRepositoryAdapter(r2dbcBomItemRepository, bomItemMapper);
    }

    @Test
    @DisplayName("Should save BOM item successfully using StepVerifier")
    void shouldSaveBomItemSuccessfully() {
        // Given
        BomItem bomItem = BomItem.create(1L, "Material", new BigDecimal("10"));
        BomItemEntity entity = new BomItemEntity();
        entity.setId(1L);
        entity.setProductId(1L);
        entity.setMaterial("Material");
        entity.setQuantity(new BigDecimal("10"));

        BomItem savedBomItem = BomItem.reconstitute(1L, 1L, "Material", new BigDecimal("10"), LocalDateTime.now(), LocalDateTime.now());

        when(bomItemMapper.toEntity(any(BomItem.class))).thenReturn(entity);
        when(r2dbcBomItemRepository.save(any(BomItemEntity.class))).thenReturn(Mono.just(entity));
        when(bomItemMapper.toDomain(any(BomItemEntity.class))).thenReturn(savedBomItem);

        // When & Then
        StepVerifier.create(bomItemRepositoryAdapter.save(bomItem))
                .expectNextMatches(b -> b.getId() != null && b.getMaterial().equals("Material"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find BOM items by product id using StepVerifier")
    void shouldFindBomItemsByProductId() {
        // Given
        Long productId = 1L;
        BomItemEntity entity1 = new BomItemEntity();
        entity1.setId(1L);
        entity1.setProductId(productId);
        entity1.setMaterial("Material 1");
        entity1.setQuantity(new BigDecimal("5"));

        BomItemEntity entity2 = new BomItemEntity();
        entity2.setId(2L);
        entity2.setProductId(productId);
        entity2.setMaterial("Material 2");
        entity2.setQuantity(new BigDecimal("10"));

        BomItem bomItem1 = BomItem.reconstitute(1L, productId, "Material 1", new BigDecimal("5"), LocalDateTime.now(), LocalDateTime.now());
        BomItem bomItem2 = BomItem.reconstitute(2L, productId, "Material 2", new BigDecimal("10"), LocalDateTime.now(), LocalDateTime.now());

        when(r2dbcBomItemRepository.findByProductId(productId)).thenReturn(Flux.just(entity1, entity2));
        when(bomItemMapper.toDomain(entity1)).thenReturn(bomItem1);
        when(bomItemMapper.toDomain(entity2)).thenReturn(bomItem2);

        // When & Then
        StepVerifier.create(bomItemRepositoryAdapter.findByProductId(productId))
                .expectNext(bomItem1)
                .expectNext(bomItem2)
                .verifyComplete();
    }

    @Test
    @DisplayName("Should return empty flux when no BOM items found using StepVerifier")
    void shouldReturnEmptyFluxWhenNoBomItemsFound() {
        // Given
        Long productId = 999L;
        when(r2dbcBomItemRepository.findByProductId(productId)).thenReturn(Flux.empty());

        // When & Then
        StepVerifier.create(bomItemRepositoryAdapter.findByProductId(productId))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should find BOM item by id using StepVerifier")
    void shouldFindBomItemById() {
        // Given
        Long bomItemId = 1L;
        BomItemEntity entity = new BomItemEntity();
        entity.setId(bomItemId);
        entity.setProductId(1L);
        entity.setMaterial("Material");
        entity.setQuantity(new BigDecimal("10"));

        BomItem bomItem = BomItem.reconstitute(bomItemId, 1L, "Material", new BigDecimal("10"), LocalDateTime.now(), LocalDateTime.now());

        when(r2dbcBomItemRepository.findById(bomItemId)).thenReturn(Mono.just(entity));
        when(bomItemMapper.toDomain(entity)).thenReturn(bomItem);

        // When & Then
        StepVerifier.create(bomItemRepositoryAdapter.findById(bomItemId))
                .expectNextMatches(b -> b.getId().equals(bomItemId))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should delete BOM item by id using StepVerifier")
    void shouldDeleteBomItemById() {
        // Given
        Long bomItemId = 1L;
        when(r2dbcBomItemRepository.deleteById(bomItemId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(bomItemRepositoryAdapter.deleteById(bomItemId))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should delete BOM items by product id using StepVerifier")
    void shouldDeleteBomItemsByProductId() {
        // Given
        Long productId = 1L;
        when(r2dbcBomItemRepository.deleteByProductId(productId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(bomItemRepositoryAdapter.deleteByProductId(productId))
                .verifyComplete();
    }
}
