package com.smart.tutor.operations.reporting;

import com.smart.tutor.operations.audit.AuditRecord;

import java.time.Instant;
import java.util.List;

public record AuditReport(
        List<AuditRecord> recentRecords,
        long totalCount,
        Instant generatedAt) {
}
