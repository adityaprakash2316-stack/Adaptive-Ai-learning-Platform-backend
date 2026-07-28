package com.smart.tutor.integration.resilience;

import com.smart.tutor.integration.exception.ServiceUnavailableException;
import com.smart.tutor.integration.metrics.IntegrationMetricsRecorder;
import com.smart.tutor.integration.resilience.fallback.FallbackService;
import com.smart.tutor.integration.resilience.retry.RetryPolicyFactory;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class ResilienceExecutor {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;
    private final RetryPolicyFactory retryPolicyFactory;
    private final FallbackService fallbackService;
    private final IntegrationMetricsRecorder integrationMetricsRecorder;

    public ResilienceExecutor(CircuitBreakerRegistry circuitBreakerRegistry,
                               RetryRegistry retryRegistry,
                               RetryPolicyFactory retryPolicyFactory,
                               FallbackService fallbackService,
                               IntegrationMetricsRecorder integrationMetricsRecorder) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
        this.retryPolicyFactory = retryPolicyFactory;
        this.fallbackService = fallbackService;
        this.integrationMetricsRecorder = integrationMetricsRecorder;
    }

    public <T> T execute(String operationName, Supplier<T> supplier, Supplier<T> fallbackSupplier) {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(operationName, CircuitBreakerConfig.ofDefaults());
        Retry retry = retryRegistry.retry(operationName, retryPolicyFactory.buildConfig());

        Supplier<T> decorated = Retry.decorateSupplier(retry,
                CircuitBreaker.decorateSupplier(circuitBreaker, supplier));

        long startedAt = System.nanoTime();
        try {
            T result = decorated.get();
            integrationMetricsRecorder.recordCall(operationName, "execute",
                    (System.nanoTime() - startedAt) / 1_000_000, true);
            return result;
        } catch (Exception exception) {
            integrationMetricsRecorder.recordCall(operationName, "execute",
                    (System.nanoTime() - startedAt) / 1_000_000, false);
            integrationMetricsRecorder.recordFallback(operationName, "execute");
            if (fallbackSupplier != null) {
                return fallbackService.fallback(operationName, fallbackSupplier, exception);
            }
            throw new ServiceUnavailableException(operationName, "Operation failed with no fallback configured", exception);
        }
    }
}
