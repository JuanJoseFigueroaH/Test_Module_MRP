package com.quanta.mrp.domain.service;

import com.quanta.mrp.domain.model.Operator;
import com.quanta.mrp.domain.port.in.OperatorUseCase;
import com.quanta.mrp.domain.port.out.OperatorApiClient;
import reactor.core.publisher.Flux;

public class OperatorService implements OperatorUseCase {

    private final OperatorApiClient operatorApiClient;

    public OperatorService(OperatorApiClient operatorApiClient) {
        this.operatorApiClient = operatorApiClient;
    }

    @Override
    public Flux<Operator> getAllOperators() {
        return operatorApiClient.fetchAllOperators();
    }
}
