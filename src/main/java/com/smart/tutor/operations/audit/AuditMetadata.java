package com.smart.tutor.operations.audit;

import java.time.Instant;

public record AuditMetadata(
        String auditId,
        Instant recordedAt,
        String correlationId) {

    public static AuditMetadata now(String correlationId) {
        return new AuditMetadata(java.util.UUID.randomUUID().toString(), Instant.now(), correlationId);
    }
}
