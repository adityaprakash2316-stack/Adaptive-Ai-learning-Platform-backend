package com.smart.tutor.event;
import java.time.LocalDateTime;
/**
 * Fired by StrategySelectionService right after a StrategyAudit row is
 * written -- the Chapter 9D counterpart to LearningDiagnosisAuditedEvent.
 * Carries the same reliability signal the audit row stores, so
 * listeners can react to "was this selection trustworthy" without
 * querying StrategyAuditRepository themselves.
 */
public record StrategyAuditedEvent(
        Long auditId,
        String strategyId,
        Long studentId,
        Long sessionId,
        boolean reliable,
        int warningFindingCount,
        LocalDateTime occurredAt
) {
    public StrategyAuditedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
