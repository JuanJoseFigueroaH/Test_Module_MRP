package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.ProductNotFoundException;
import com.quanta.mrp.domain.model.Product;
import com.quanta.mrp.domain.port.in.ProductUseCase;
import com.quanta.mrp.domain.port.out.ProductRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ProductService implements ProductUseCase {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Mono<Product> createProduct(String name, Long userId) {
        var product = Product.create(name, userId);
        return productRepository.save(product);
    }

    @Override
    public Mono<Product> getProductById(Long id, Long userId) {
        return productRepository.findByIdAndUserId(id, userId)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)));
    }

    @Override
    public Flux<Product> getAllProducts(Long userId) {
        return productRepository.findAllByUserId(userId);
    }

    @Override
    public Mono<Void> deleteProduct(Long id, Long userId) {
        return productRepository.existsByIdAndUserId(id, userId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ProductNotFoundException(id));
                    }
                    return productRepository.deleteByIdAndUserId(id, userId);
                });
    }
}
