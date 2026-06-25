package com.quanta.mrp.domain.port.out;

import com.quanta.mrp.domain.model.BomItem;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BomItemRepository {
    
    Mono<BomItem> save(BomItem bomItem);
    
    Mono<BomItem> findById(Long id);
    
    Flux<BomItem> findByProductId(Long productId);
    
    Mono<Void> deleteById(Long id);
    
    Mono<Void> deleteByProductId(Long productId);
}
