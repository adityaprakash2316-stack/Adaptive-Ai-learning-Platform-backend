package com.smart.tutor.operations.audit;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AuditService {

    private final AuditPublisher auditPublisher;
    private final AuditStore auditStore;

    public AuditService(AuditPublisher auditPublisher, AuditStore auditStore) {
        this.auditPublisher = auditPublisher;
        this.auditStore = auditStore;
    }

    public AuditRecord recordAction(String actor, String action, String targetType, String targetId, String outcome) {
        return auditPublisher.publish(new AuditContext(actor, action, targetType, targetId), outcome, Map.of());
    }

    public List<AuditRecord> query(AuditRecordFilter filter) {
        return auditStore.findAll(filter);
    }
}
