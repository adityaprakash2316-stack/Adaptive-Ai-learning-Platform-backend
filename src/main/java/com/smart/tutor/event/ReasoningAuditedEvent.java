package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by ReasoningService right after a ReasoningAudit row is
 * written -- the Chapter 9B counterpart to
 * DecisionContextValidatedEvent. Carries the same reliability signal
 * the audit row stores, so listeners can react to "was this reasoning
 * result trustworthy" without querying ReasoningAuditRepository
 * themselves.
 */
public record ReasoningAuditedEvent(
        Long auditId,
        String reasoningId,
        Long studentId,
        Long sessionId,
        boolean reliable,
        int criticalFindingCount,
        LocalDateTime occurredAt
) {
    public ReasoningAuditedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
