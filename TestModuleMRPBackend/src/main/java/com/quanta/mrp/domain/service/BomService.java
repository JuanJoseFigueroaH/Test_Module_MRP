package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.ProductNotFoundException;
import com.quanta.mrp.domain.model.BomItem;
import com.quanta.mrp.domain.port.in.BomUseCase;
import com.quanta.mrp.domain.port.out.BomItemRepository;
import com.quanta.mrp.domain.port.out.ProductRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public class BomService implements BomUseCase {

    private final BomItemRepository bomItemRepository;
    private final ProductRepository productRepository;

    public BomService(BomItemRepository bomItemRepository, ProductRepository productRepository) {
        this.bomItemRepository = bomItemRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Mono<BomItem> addMaterialToProduct(Long productId, String material, BigDecimal quantity, Long userId) {
        return productRepository.existsByIdAndUserId(productId, userId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ProductNotFoundException(productId));
                    }
                    var bomItem = BomItem.create(productId, material, quantity);
                    return bomItemRepository.save(bomItem);
                });
    }

    @Override
    public Flux<BomItem> getBomItemsByProductId(Long productId, Long userId) {
        return productRepository.existsByIdAndUserId(productId, userId)
                .flatMapMany(exists -> {
                    if (!exists) {
                        return Flux.error(new ProductNotFoundException(productId));
                    }
                    return bomItemRepository.findByProductId(productId);
                });
    }

    @Override
    public Mono<Void> deleteBomItem(Long id, Long productId, Long userId) {
        return productRepository.existsByIdAndUserId(productId, userId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ProductNotFoundException(productId));
                    }
                    return bomItemRepository.deleteById(id);
                });
    }
}
