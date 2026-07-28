package com.smart.tutor.integration.logging;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ExecutionLogger {

    private final StructuredLogger structuredLogger;

    public ExecutionLogger(StructuredLogger structuredLogger) {
        this.structuredLogger = structuredLogger;
    }

    public void logStart(String operation) {
        structuredLogger.info("execution.start", Map.of("operation", operation));
    }

    public void logEnd(String operation, long durationMs, boolean success) {
        structuredLogger.info("execution.end", Map.of(
                "operation", operation,
                "durationMs", durationMs,
                "success", success));
    }

    public void logFailure(String operation, long durationMs, Throwable throwable) {
        structuredLogger.error("execution.failure", Map.of(
                "operation", operation,
                "durationMs", durationMs), throwable);
    }
}
