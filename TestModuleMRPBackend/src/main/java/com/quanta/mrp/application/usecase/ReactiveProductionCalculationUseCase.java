package com.quanta.mrp.application.usecase;

import com.quanta.mrp.domain.model.ProductionCalculation;
import reactor.core.publisher.Mono;

public interface ReactiveProductionCalculationUseCase {
    
    Mono<ProductionCalculation> calculateMaterialsForProduction(Long productId, int quantity);
}
