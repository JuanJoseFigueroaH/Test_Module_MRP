package com.quanta.mrp.application.adapter;

import com.quanta.mrp.domain.model.BomItem;
import com.quanta.mrp.domain.port.in.BomUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Component
public class ReactiveBomAdapter {

    private final BomUseCase bomUseCase;

    public ReactiveBomAdapter(BomUseCase bomUseCase) {
        this.bomUseCase = bomUseCase;
    }

    public Mono<BomItem> addMaterialToProduct(Long productId, String material, BigDecimal quantity, Long userId) {
        return bomUseCase.addMaterialToProduct(productId, material, quantity, userId);
    }

    public Flux<BomItem> getBomItemsByProductId(Long productId, Long userId) {
        return bomUseCase.getBomItemsByProductId(productId, userId);
    }

    public Mono<Void> deleteBomItem(Long id, Long productId, Long userId) {
        return bomUseCase.deleteBomItem(id, productId, userId);
    }
}
