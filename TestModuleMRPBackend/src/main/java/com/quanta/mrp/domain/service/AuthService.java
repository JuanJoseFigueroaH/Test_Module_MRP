package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.exception.AuthenticationException;
import com.quanta.mrp.domain.exception.UserAlreadyExistsException;
import com.quanta.mrp.domain.model.User;
import com.quanta.mrp.domain.port.in.AuthUseCase;
import com.quanta.mrp.domain.port.out.PasswordHasher;
import com.quanta.mrp.domain.port.out.UserRepository;
import reactor.core.publisher.Mono;

public class AuthService implements AuthUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AuthService(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public Mono<User> register(String email, String password, String name) {
        return userRepository.existsByEmail(email.toLowerCase().trim())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new UserAlreadyExistsException(email));
                    }
                    String encodedPassword = passwordHasher.hash(password);
                    User user = User.create(email, encodedPassword, name);
                    return userRepository.save(user);
                });
    }

    @Override
    public Mono<User> authenticate(String email, String password) {
        return userRepository.findByEmail(email.toLowerCase().trim())
                .switchIfEmpty(Mono.error(new AuthenticationException("Credenciales inválidas")))
                .flatMap(user -> {
                    if (passwordHasher.matches(password, user.getPassword())) {
                        return Mono.just(user);
                    }
                    return Mono.error(new AuthenticationException("Credenciales inválidas"));
                });
    }
}
