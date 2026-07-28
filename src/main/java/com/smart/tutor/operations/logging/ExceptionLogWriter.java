package com.smart.tutor.operations.logging;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ExceptionLogWriter {

    private final CentralLoggingService centralLoggingService;

    public ExceptionLogWriter(CentralLoggingService centralLoggingService) {
        this.centralLoggingService = centralLoggingService;
    }

    public void logException(String context, Throwable throwable) {
        centralLoggingService.logError("exception.captured", Map.of(
                "context", context,
                "exceptionType", throwable.getClass().getSimpleName()), throwable);
    }
}
