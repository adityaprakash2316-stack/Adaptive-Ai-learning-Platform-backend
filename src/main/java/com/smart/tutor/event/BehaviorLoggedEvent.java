package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by BehaviorService right after a StudentBehavior row is
 * successfully persisted (i.e. it passed validation and wasn't a
 * duplicate). StudentLearningProfileService listens to this to keep the
 * digital twin continuously up to date -- see the module-3 javadoc on
 * StudentLearningProfileService for why this is "recompute on every row"
 * rather than a scheduled job.
 */
public record BehaviorLoggedEvent(
        Long behaviorId,
        Long studentId,
        Long sessionId,
        Long conceptId,
        String source,
        String behaviorPrediction,
        LocalDateTime occurredAt
) {
    public BehaviorLoggedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
