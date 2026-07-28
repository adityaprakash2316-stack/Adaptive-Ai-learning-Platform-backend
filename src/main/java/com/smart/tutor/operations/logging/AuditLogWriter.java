package com.smart.tutor.operations.logging;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AuditLogWriter {

    private final CentralLoggingService centralLoggingService;

    public AuditLogWriter(CentralLoggingService centralLoggingService) {
        this.centralLoggingService = centralLoggingService;
    }

    public void logAuditEvent(String action, String actor, String outcome) {
        centralLoggingService.logInfo("audit.event", Map.of(
                "action", action,
                "actor", actor,
                "outcome", outcome));
    }
}
