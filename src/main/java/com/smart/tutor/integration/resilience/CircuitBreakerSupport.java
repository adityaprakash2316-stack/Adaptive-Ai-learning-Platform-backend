package com.smart.tutor.integration.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Component;

@Component
public class CircuitBreakerSupport {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public CircuitBreakerSupport(CircuitBreakerRegistry circuitBreakerRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    public CircuitBreaker.State stateOf(String operationName) {
        return circuitBreakerRegistry.circuitBreaker(operationName, CircuitBreakerConfig.ofDefaults()).getState();
    }
}
