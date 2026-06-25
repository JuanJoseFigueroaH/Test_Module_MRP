package com.quanta.mrp.domain.port.out;

import com.quanta.mrp.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {
    
    Mono<Product> save(Product product);
    
    Mono<Product> findById(Long id);
    
    Mono<Product> findByIdAndUserId(Long id, Long userId);
    
    Flux<Product> findAll();
    
    Flux<Product> findAllByUserId(Long userId);
    
    Mono<Void> deleteById(Long id);
    
    Mono<Void> deleteByIdAndUserId(Long id, Long userId);
    
    Mono<Boolean> existsById(Long id);
    
    Mono<Boolean> existsByIdAndUserId(Long id, Long userId);
}
