package com.smart.tutor.operations.audit;

import java.time.Instant;

public record AuditRecord(
        String auditId,
        Instant recordedAt,
        String actor,
        String action,
        String targetType,
        String targetId,
        String outcome,
        String correlationId) {

    public static AuditRecord from(AuditEvent auditEvent) {
        return new AuditRecord(
                auditEvent.metadata().auditId(),
                auditEvent.metadata().recordedAt(),
                auditEvent.context().actor(),
                auditEvent.context().action(),
                auditEvent.context().targetType(),
                auditEvent.context().targetId(),
                auditEvent.outcome(),
                auditEvent.metadata().correlationId());
    }
}
