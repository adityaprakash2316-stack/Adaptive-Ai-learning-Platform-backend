package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired once per student turn, after TutoringService has finished
 * validating the AI response and persisting the new session state.
 *
 * Nothing consumes this yet (Phase 1 of the roadmap deliberately ships it
 * with zero listeners) -- it exists so Phase 2 (StudentBehaviorEvent
 * logging) and later analytics/feature-extraction listeners can attach
 * without ever touching TutoringService again.
 */
public record TurnCompletedEvent(
        Long sessionId,
        Long studentId,
        Long conceptId,
        String sessionStatus,
        int hintLevel,
        int attemptCount,
        int verificationRound,
        String classifiedIntent,
        Double aiConfidence,
        boolean cheatingFlagged,
        LocalDateTime occurredAt
) {
    public TurnCompletedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
