package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by BehaviorLogger whenever BehaviorAnalyzer runs (HINT and
 * VERIFICATION rows only -- see BehaviorLogger javadoc). Separate from
 * BehaviorLoggedEvent because a prediction is a distinct fact from "a row
 * was saved": teacher-facing alerting (e.g. "student just got flagged
 * FRUSTRATED") can subscribe to this without caring about persistence
 * details.
 */
public record BehaviorPredictedEvent(
        Long studentId,
        Long sessionId,
        String label,
        double confidence,
        String recommendedAction,
        LocalDateTime occurredAt
) {
    public BehaviorPredictedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
