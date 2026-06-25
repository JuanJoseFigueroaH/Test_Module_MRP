package com.quanta.mrp.infrastructure.persistence.adapter;

import com.quanta.mrp.domain.model.User;
import com.quanta.mrp.domain.port.out.UserRepository;
import com.quanta.mrp.infrastructure.persistence.mapper.UserMapper;
import com.quanta.mrp.infrastructure.persistence.repository.R2dbcUserRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final R2dbcUserRepository r2dbcUserRepository;
    private final UserMapper userMapper;

    public UserRepositoryAdapter(R2dbcUserRepository r2dbcUserRepository, UserMapper userMapper) {
        this.r2dbcUserRepository = r2dbcUserRepository;
        this.userMapper = userMapper;
    }

    @Override
    public Mono<User> save(User user) {
        var entity = userMapper.toEntity(user);
        return r2dbcUserRepository.save(entity)
                .map(userMapper::toDomain);
    }

    @Override
    public Mono<User> findByEmail(String email) {
        return r2dbcUserRepository.findByEmail(email)
                .map(userMapper::toDomain);
    }

    @Override
    public Mono<Boolean> existsByEmail(String email) {
        return r2dbcUserRepository.existsByEmail(email);
    }
}
