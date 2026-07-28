package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by DecisionContextService after DecisionValidator#evaluatePolicies
 * runs. Carries only counts, not the policy names/violations themselves
 * -- a listener that needs the detail should query the audit trail
 * (DecisionContextAudit) rather than this event growing a second copy
 * of that data.
 */
public record DecisionPolicyEvaluatedEvent(
        String contextId,
        Long studentId,
        Long sessionId,
        int satisfiedCount,
        int violationCount,
        LocalDateTime occurredAt
) {
    public DecisionPolicyEvaluatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
