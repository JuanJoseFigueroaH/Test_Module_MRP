package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.InvalidQuantityException;
import com.quanta.mrp.domain.exception.ProductNotFoundException;
import com.quanta.mrp.domain.model.MaterialRequirement;
import com.quanta.mrp.domain.model.ProductionCalculation;
import com.quanta.mrp.domain.port.in.ProductionCalculationUseCase;
import com.quanta.mrp.domain.port.out.BomItemRepository;
import com.quanta.mrp.domain.port.out.ProductRepository;
import reactor.core.publisher.Mono;

public class ProductionCalculationService implements ProductionCalculationUseCase {

    private final ProductRepository productRepository;
    private final BomItemRepository bomItemRepository;

    public ProductionCalculationService(ProductRepository productRepository, BomItemRepository bomItemRepository) {
        this.productRepository = productRepository;
        this.bomItemRepository = bomItemRepository;
    }

    @Override
    public Mono<ProductionCalculation> calculateMaterialsForProduction(Long productId, int quantity, Long userId) {
        if (quantity <= 0) {
            return Mono.error(new InvalidQuantityException("Production quantity must be greater than zero"));
        }

        return productRepository.findByIdAndUserId(productId, userId)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(productId)))
                .flatMap(product -> 
                    bomItemRepository.findByProductId(productId)
                            .map(bomItem -> new MaterialRequirement(
                                    bomItem.getMaterial(),
                                    bomItem.calculateRequired(quantity)
                            ))
                            .collectList()
                            .map(materials -> new ProductionCalculation(product.getName(), quantity, materials))
                );
    }
}
