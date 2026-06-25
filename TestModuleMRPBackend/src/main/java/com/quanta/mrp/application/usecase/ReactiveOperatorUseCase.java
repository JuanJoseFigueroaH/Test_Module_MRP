package com.quanta.mrp.application.usecase;

import com.quanta.mrp.domain.model.Operator;
import reactor.core.publisher.Flux;

public interface ReactiveOperatorUseCase {
    
    Flux<Operator> getAllOperators();
}
