package com.quanta.mrp.application.adapter;

import com.quanta.mrp.domain.model.Operator;
import com.quanta.mrp.domain.port.in.OperatorUseCase;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class ReactiveOperatorAdapter {

    private final OperatorUseCase operatorUseCase;

    public ReactiveOperatorAdapter(OperatorUseCase operatorUseCase) {
        this.operatorUseCase = operatorUseCase;
    }

    public Flux<Operator> getAllOperators() {
        return operatorUseCase.getAllOperators();
    }
}
