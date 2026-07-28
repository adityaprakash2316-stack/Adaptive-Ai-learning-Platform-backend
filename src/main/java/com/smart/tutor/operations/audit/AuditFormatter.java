package com.smart.tutor.operations.audit;

import org.springframework.stereotype.Component;

@Component
public class AuditFormatter {

    public String formatAsLine(AuditRecord auditRecord) {
        return "[" + auditRecord.recordedAt() + "] actor=" + auditRecord.actor()
                + " action=" + auditRecord.action()
                + " target=" + auditRecord.targetType() + ":" + auditRecord.targetId()
                + " outcome=" + auditRecord.outcome()
                + " correlationId=" + auditRecord.correlationId();
    }
}
