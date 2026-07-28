package com.smart.tutor.operations.audit;

import java.util.Map;

public record AuditEvent(
        AuditMetadata metadata,
        AuditContext context,
        String outcome,
        Map<String, Object> details) {

    public AuditEvent {
        details = details == null ? Map.of() : Map.copyOf(details);
    }
}
