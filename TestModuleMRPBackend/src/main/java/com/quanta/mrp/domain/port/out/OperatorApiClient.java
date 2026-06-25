package com.quanta.mrp.domain.port.out;

import com.quanta.mrp.domain.model.Operator;
import reactor.core.publisher.Flux;

public interface OperatorApiClient {
    
    Flux<Operator> fetchAllOperators();
}
