package com.smart.tutor.operations.audit;

import com.smart.tutor.operations.configuration.AuditProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

@Component
public class AuditStore {

    private final ConcurrentLinkedDeque<AuditRecord> records = new ConcurrentLinkedDeque<>();
    private final AuditProperties auditProperties;

    public AuditStore(AuditProperties auditProperties) {
        this.auditProperties = auditProperties;
    }

    public void add(AuditRecord auditRecord) {
        records.addFirst(auditRecord);
        while (records.size() > auditProperties.getRetainedRecords()) {
            records.removeLast();
        }
    }

    public List<AuditRecord> findAll(AuditRecordFilter filter) {
        return records.stream()
                .filter(record -> filter == null || filter.matches(record))
                .collect(Collectors.toList());
    }
}
