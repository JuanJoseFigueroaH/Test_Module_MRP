package com.quanta.mrp.application.adapter;

import com.quanta.mrp.domain.model.Product;
import com.quanta.mrp.domain.port.in.ProductUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ReactiveProductAdapter {

    private final ProductUseCase productUseCase;

    public ReactiveProductAdapter(ProductUseCase productUseCase) {
        this.productUseCase = productUseCase;
    }

    public Mono<Product> createProduct(String name, Long userId) {
        return productUseCase.createProduct(name, userId);
    }

    public Mono<Product> getProductById(Long id, Long userId) {
        return productUseCase.getProductById(id, userId);
    }

    public Flux<Product> getAllProducts(Long userId) {
        return productUseCase.getAllProducts(userId);
    }

    public Mono<Void> deleteProduct(Long id, Long userId) {
        return productUseCase.deleteProduct(id, userId);
    }
}
