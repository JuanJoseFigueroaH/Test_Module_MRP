package com.quanta.mrp.infrastructure.persistence.adapter;

import com.quanta.mrp.domain.model.Product;
import com.quanta.mrp.domain.port.out.ProductRepository;
import com.quanta.mrp.infrastructure.persistence.mapper.ProductMapper;
import com.quanta.mrp.infrastructure.persistence.repository.R2dbcProductRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ProductRepositoryAdapter implements ProductRepository {

    private final R2dbcProductRepository r2dbcProductRepository;
    private final ProductMapper productMapper;

    public ProductRepositoryAdapter(R2dbcProductRepository r2dbcProductRepository, 
                                    ProductMapper productMapper) {
        this.r2dbcProductRepository = r2dbcProductRepository;
        this.productMapper = productMapper;
    }

    @Override
    public Mono<Product> save(Product product) {
        var entity = productMapper.toEntity(product);
        return r2dbcProductRepository.save(entity)
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Product> findById(Long id) {
        return r2dbcProductRepository.findById(id)
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Product> findByIdAndUserId(Long id, Long userId) {
        return r2dbcProductRepository.findByIdAndUserIdAndDeletedAtIsNull(id, userId)
                .map(productMapper::toDomain);
    }

    @Override
    public Flux<Product> findAll() {
        return r2dbcProductRepository.findAll()
                .filter(entity -> entity.getDeletedAt() == null)
                .map(productMapper::toDomain);
    }

    @Override
    public Flux<Product> findAllByUserId(Long userId) {
        return r2dbcProductRepository.findByUserIdAndDeletedAtIsNull(userId)
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return r2dbcProductRepository.deleteById(id);
    }

    @Override
    public Mono<Void> deleteByIdAndUserId(Long id, Long userId) {
        return r2dbcProductRepository.findByIdAndUserIdAndDeletedAtIsNull(id, userId)
                .flatMap(entity -> {
                    entity.setDeletedAt(java.time.LocalDateTime.now());
                    entity.setUpdatedAt(java.time.LocalDateTime.now());
                    return r2dbcProductRepository.save(entity);
                })
                .then();
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        return r2dbcProductRepository.existsById(id);
    }

    @Override
    public Mono<Boolean> existsByIdAndUserId(Long id, Long userId) {
        return r2dbcProductRepository.existsByIdAndUserIdAndDeletedAtIsNull(id, userId);
    }
}
