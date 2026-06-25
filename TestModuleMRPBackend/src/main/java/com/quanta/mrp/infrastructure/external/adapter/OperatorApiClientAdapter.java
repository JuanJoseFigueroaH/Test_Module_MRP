package com.quanta.mrp.infrastructure.external.adapter;

import com.quanta.mrp.domain.exception.ExternalServiceException;
import com.quanta.mrp.domain.model.Operator;
import com.quanta.mrp.domain.port.out.OperatorApiClient;
import com.quanta.mrp.infrastructure.external.dto.ExternalUserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;

@Component
public class OperatorApiClientAdapter implements OperatorApiClient {

    private static final Logger log = LoggerFactory.getLogger(OperatorApiClientAdapter.class);

    private final WebClient webClient;
    private final int timeout;

    public OperatorApiClientAdapter(
            WebClient.Builder webClientBuilder,
            @Value("${external.api.operators.url}") String baseUrl,
            @Value("${external.api.operators.timeout}") int timeout) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.timeout = timeout;
    }

    @Override
    public Flux<Operator> fetchAllOperators() {
        return webClient.get()
                .uri("/users")
                .retrieve()
                .bodyToFlux(ExternalUserDto.class)
                .map(this::mapToOperator)
                .timeout(Duration.ofMillis(timeout))
                .retryWhen(Retry.backoff(3, Duration.ofMillis(500))
                        .maxBackoff(Duration.ofSeconds(5))
                        .filter(this::isRetryableException)
                        .doBeforeRetry(signal -> log.warn("Retrying external API call, attempt: {}", 
                                signal.totalRetries() + 1)))
                .onBackpressureBuffer(100)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    log.error("Error fetching operators from external API: {} - {}", 
                            ex.getStatusCode(), ex.getMessage());
                    return Flux.error(new ExternalServiceException(
                            "Failed to fetch operators: " + ex.getStatusCode()));
                })
                .onErrorResume(java.util.concurrent.TimeoutException.class, ex -> {
                    log.error("Timeout fetching operators from external API after {}ms", timeout);
                    return Flux.error(new ExternalServiceException("External service timeout after " + timeout + "ms"));
                })
                .doOnError(ex -> log.error("Unexpected error fetching operators: {}", ex.getMessage()))
                .cache(Duration.ofMinutes(5));
    }

    private boolean isRetryableException(Throwable ex) {
        if (ex instanceof WebClientResponseException wcEx) {
            return wcEx.getStatusCode().is5xxServerError();
        }
        return ex instanceof java.util.concurrent.TimeoutException;
    }

    private Operator mapToOperator(ExternalUserDto dto) {
        return new Operator(
                dto.id(),
                dto.name(),
                dto.email(),
                dto.phone()
        );
    }
}
