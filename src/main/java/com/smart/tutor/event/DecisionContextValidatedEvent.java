package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by DecisionContextService after DecisionValidator#validate runs,
 * whether or not the resulting ValidationReport was valid -- listeners
 * decide what "invalid" means for them (e.g. a future dashboard alert),
 * this chapter's own code never branches on it beyond emitting the fact.
 */
public record DecisionContextValidatedEvent(
        String contextId,
        Long studentId,
        Long sessionId,
        boolean valid,
        int findingCount,
        LocalDateTime occurredAt
) {
    public DecisionContextValidatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
