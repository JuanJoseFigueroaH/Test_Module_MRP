package com.quanta.mrp.infrastructure.persistence.repository;

import com.quanta.mrp.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface R2dbcUserRepository extends ReactiveCrudRepository<UserEntity, Long> {
    
    Mono<UserEntity> findByEmail(String email);
    
    Mono<Boolean> existsByEmail(String email);
}
