package com.smart.tutor.operations.logging;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SecurityLogPlaceholder {

    private final CentralLoggingService centralLoggingService;

    public SecurityLogPlaceholder(CentralLoggingService centralLoggingService) {
        this.centralLoggingService = centralLoggingService;
    }

    public void logSecurityEvent(String eventType, String subject) {
        centralLoggingService.logInfo("security.event.placeholder", Map.of(
                "eventType", eventType,
                "subject", subject));
    }
}
