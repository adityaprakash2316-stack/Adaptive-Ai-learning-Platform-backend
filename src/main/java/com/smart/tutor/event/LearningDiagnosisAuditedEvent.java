package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by LearningDiagnosisService right after a LearningDiagnosisAudit
 * row is written -- the Chapter 9C counterpart to ReasoningAuditedEvent.
 * Carries the same reliability signal the audit row stores, so
 * listeners can react to "was this diagnosis trustworthy" without
 * querying LearningDiagnosisAuditRepository themselves.
 */
public record LearningDiagnosisAuditedEvent(
        Long auditId,
        String diagnosisId,
        Long studentId,
        Long sessionId,
        boolean reliable,
        int criticalFindingCount,
        LocalDateTime occurredAt
) {
    public LearningDiagnosisAuditedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
