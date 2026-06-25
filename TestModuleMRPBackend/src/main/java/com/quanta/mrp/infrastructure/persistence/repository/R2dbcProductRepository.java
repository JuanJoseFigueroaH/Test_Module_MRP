package com.quanta.mrp.infrastructure.persistence.repository;

import com.quanta.mrp.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface R2dbcProductRepository extends ReactiveCrudRepository<ProductEntity, Long> {
    
    Flux<ProductEntity> findByUserIdAndDeletedAtIsNull(Long userId);
    
    Mono<ProductEntity> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);
    
    Mono<Boolean> existsByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);
}
