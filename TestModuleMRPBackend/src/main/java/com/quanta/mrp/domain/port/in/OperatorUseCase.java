package com.quanta.mrp.domain.port.in;

import com.quanta.mrp.domain.model.Operator;
import reactor.core.publisher.Flux;

public interface OperatorUseCase {
    
    Flux<Operator> getAllOperators();
}
