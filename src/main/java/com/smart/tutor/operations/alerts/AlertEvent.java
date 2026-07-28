package com.smart.tutor.operations.alerts;

import java.time.Instant;

public record AlertEvent(
        String alertId,
        String ruleName,
        AlertSeverity severity,
        String message,
        Instant raisedAt) {

    public static AlertEvent raise(String ruleName, AlertSeverity severity, String message) {
        return new AlertEvent(java.util.UUID.randomUUID().toString(), ruleName, severity, message, Instant.now());
    }
}
