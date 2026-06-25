package com.quanta.mrp.domain.port.in;

import com.quanta.mrp.domain.model.User;
import reactor.core.publisher.Mono;

public interface AuthUseCase {
    
    Mono<User> register(String email, String password, String name);
    
    Mono<User> authenticate(String email, String password);
}
