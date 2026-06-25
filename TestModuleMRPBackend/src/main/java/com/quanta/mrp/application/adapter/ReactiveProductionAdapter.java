package com.quanta.mrp.application.adapter;

import com.quanta.mrp.domain.model.ProductionCalculation;
import com.quanta.mrp.domain.port.in.ProductionCalculationUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ReactiveProductionAdapter {

    private final ProductionCalculationUseCase productionCalculationUseCase;

    public ReactiveProductionAdapter(ProductionCalculationUseCase productionCalculationUseCase) {
        this.productionCalculationUseCase = productionCalculationUseCase;
    }

    public Mono<ProductionCalculation> calculateMaterialsForProduction(Long productId, int quantity, Long userId) {
        return productionCalculationUseCase.calculateMaterialsForProduction(productId, quantity, userId);
    }
}
