package com.quanta.mrp.domain.port.out;

import com.quanta.mrp.domain.model.User;
import reactor.core.publisher.Mono;

public interface UserRepository {
    
    Mono<User> save(User user);
    
    Mono<User> findByEmail(String email);
    
    Mono<Boolean> existsByEmail(String email);
}
