package com.quanta.mrp.infrastructure.persistence.repository;

import com.quanta.mrp.infrastructure.persistence.entity.BomItemEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface R2dbcBomItemRepository extends ReactiveCrudRepository<BomItemEntity, Long> {
    
    Flux<BomItemEntity> findByProductId(Long productId);
    
    Mono<Void> deleteByProductId(Long productId);
}
