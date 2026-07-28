package com.smart.tutor.integration.resilience;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class RateLimiterSupport {

    private final RateLimiterRegistry rateLimiterRegistry;

    public RateLimiterSupport(RateLimiterRegistry rateLimiterRegistry) {
        this.rateLimiterRegistry = rateLimiterRegistry;
    }

    public <T> T executeRateLimited(String operationName, Supplier<T> supplier) {
        RateLimiter rateLimiter = rateLimiterRegistry.rateLimiter(operationName, RateLimiterConfig.ofDefaults());
        return RateLimiter.decorateSupplier(rateLimiter, supplier).get();
    }
}
