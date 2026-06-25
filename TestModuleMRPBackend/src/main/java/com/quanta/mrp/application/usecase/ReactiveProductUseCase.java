package com.quanta.mrp.application.usecase;

import com.quanta.mrp.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReactiveProductUseCase {
    
    Mono<Product> createProduct(String name, Long userId);
    
    Mono<Product> getProductById(Long id, Long userId);
    
    Flux<Product> getAllProducts(Long userId);
    
    Mono<Void> deleteProduct(Long id, Long userId);
}
