package com.smart.tutor.operations.logging;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PerformanceLogWriter {

    private final CentralLoggingService centralLoggingService;

    public PerformanceLogWriter(CentralLoggingService centralLoggingService) {
        this.centralLoggingService = centralLoggingService;
    }

    public void logExecution(String operation, long durationMs, boolean success) {
        centralLoggingService.logInfo("performance.execution", Map.of(
                "operation", operation,
                "durationMs", durationMs,
                "success", success));
    }
}
