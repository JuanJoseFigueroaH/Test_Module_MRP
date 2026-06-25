package com.quanta.mrp.domain.port.in;

import com.quanta.mrp.domain.model.ProductionCalculation;
import reactor.core.publisher.Mono;

public interface ProductionCalculationUseCase {
    
    Mono<ProductionCalculation> calculateMaterialsForProduction(Long productId, int quantity, Long userId);
}
