package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by DecisionContextService after DecisionRuleEngine#evaluate
 * runs. Per Chapter 9A's scope, this reports which rules were
 * satisfied/failed as plain facts -- it is never itself, nor does it
 * trigger, a tutoring action.
 */
public record DecisionRuleEvaluatedEvent(
        String contextId,
        Long studentId,
        Long sessionId,
        int satisfiedCount,
        int failedCount,
        LocalDateTime occurredAt
) {
    public DecisionRuleEvaluatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
