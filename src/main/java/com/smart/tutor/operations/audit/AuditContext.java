package com.smart.tutor.operations.audit;

public record AuditContext(
        String actor,
        String action,
        String targetType,
        String targetId) {
}
