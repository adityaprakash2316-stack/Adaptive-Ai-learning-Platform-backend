package com.smart.tutor.integration.resilience.fallback;

import com.smart.tutor.integration.logging.StructuredLogger;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Supplier;

@Component
public class FallbackRegistry implements FallbackService {

    private final StructuredLogger structuredLogger;

    public FallbackRegistry(StructuredLogger structuredLogger) {
        this.structuredLogger = structuredLogger;
    }

    @Override
    public <T> T fallback(String operation, Supplier<T> defaultValueSupplier, Throwable throwable) {
        structuredLogger.warn("resilience.fallback_triggered", Map.of(
                "operation", operation,
                "reason", String.valueOf(throwable.getMessage())));
        return defaultValueSupplier.get();
    }
}
