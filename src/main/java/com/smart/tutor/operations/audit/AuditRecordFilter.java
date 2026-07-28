package com.smart.tutor.operations.audit;

public record AuditRecordFilter(
        String actor,
        String action,
        String targetType) {

    public boolean matches(AuditRecord auditRecord) {
        if (actor != null && !actor.equals(auditRecord.actor())) {
            return false;
        }
        if (action != null && !action.equals(auditRecord.action())) {
            return false;
        }
        return targetType == null || targetType.equals(auditRecord.targetType());
    }
}
