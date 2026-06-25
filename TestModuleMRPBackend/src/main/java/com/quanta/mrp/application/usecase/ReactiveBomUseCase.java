package com.quanta.mrp.application.usecase;

import com.quanta.mrp.domain.model.BomItem;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface ReactiveBomUseCase {
    
    Mono<BomItem> addMaterialToProduct(Long productId, String material, BigDecimal quantity, Long userId);
    
    Flux<BomItem> getBomItemsByProductId(Long productId, Long userId);
    
    Mono<Void> deleteBomItem(Long id, Long productId, Long userId);
}
