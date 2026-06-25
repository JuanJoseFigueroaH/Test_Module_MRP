package com.quanta.mrp.infrastructure.persistence.adapter;

import com.quanta.mrp.domain.model.BomItem;
import com.quanta.mrp.domain.port.out.BomItemRepository;
import com.quanta.mrp.infrastructure.persistence.mapper.BomItemMapper;
import com.quanta.mrp.infrastructure.persistence.repository.R2dbcBomItemRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class BomItemRepositoryAdapter implements BomItemRepository {

    private final R2dbcBomItemRepository r2dbcBomItemRepository;
    private final BomItemMapper bomItemMapper;

    public BomItemRepositoryAdapter(R2dbcBomItemRepository r2dbcBomItemRepository, 
                                    BomItemMapper bomItemMapper) {
        this.r2dbcBomItemRepository = r2dbcBomItemRepository;
        this.bomItemMapper = bomItemMapper;
    }

    @Override
    public Mono<BomItem> save(BomItem bomItem) {
        var entity = bomItemMapper.toEntity(bomItem);
        return r2dbcBomItemRepository.save(entity)
                .map(bomItemMapper::toDomain);
    }

    @Override
    public Mono<BomItem> findById(Long id) {
        return r2dbcBomItemRepository.findById(id)
                .map(bomItemMapper::toDomain);
    }

    @Override
    public Flux<BomItem> findByProductId(Long productId) {
        return r2dbcBomItemRepository.findByProductId(productId)
                .map(bomItemMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return r2dbcBomItemRepository.deleteById(id);
    }

    @Override
    public Mono<Void> deleteByProductId(Long productId) {
        return r2dbcBomItemRepository.deleteByProductId(productId);
    }
}
