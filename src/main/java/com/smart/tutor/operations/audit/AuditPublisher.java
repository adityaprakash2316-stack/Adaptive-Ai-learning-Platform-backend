package com.smart.tutor.operations.audit;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.operations.logging.AuditLogWriter;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AuditPublisher {

    private final AuditStore auditStore;
    private final AuditLogWriter auditLogWriter;

    public AuditPublisher(AuditStore auditStore, AuditLogWriter auditLogWriter) {
        this.auditStore = auditStore;
        this.auditLogWriter = auditLogWriter;
    }

    public AuditRecord publish(AuditContext auditContext, String outcome, Map<String, Object> details) {
        AuditEvent auditEvent = new AuditEvent(
                AuditMetadata.now(CorrelationIdHolder.getOrGenerate()),
                auditContext,
                outcome,
                details);
        AuditRecord auditRecord = AuditRecord.from(auditEvent);
        auditStore.add(auditRecord);
        auditLogWriter.logAuditEvent(auditContext.action(), auditContext.actor(), outcome);
        return auditRecord;
    }
}
