package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired when a student's mastery for a concept crosses into MASTERED
 * (session finalized as MASTERED by DecisionEngine). Separate from
 * TurnCompletedEvent so listeners that only care about mastery milestones
 * (e.g. badges, notifications, streak tracking) don't have to filter every
 * turn themselves.
 */
public record MasteryAchievedEvent(
        Long studentId,
        Long conceptId,
        Long sessionId,
        double masteryScore,
        LocalDateTime occurredAt
) {
    public MasteryAchievedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
