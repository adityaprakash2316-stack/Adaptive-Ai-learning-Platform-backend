package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired after StudentLearningProfileService finishes an upsert of the
 * student's digital twin. Deliberately does NOT re-trigger
 * BehaviorLoggedEvent handling (no recursion) -- this is the "profile is
 * now current" signal for anything downstream, such as Module 4's memory
 * context or future dashboards, that wants to react to a profile change
 * without re-deriving it itself.
 */
public record LearningProfileUpdatedEvent(
        Long studentId,
        String learningStyle,
        double masteryTrend,
        LocalDateTime occurredAt
) {
    public LearningProfileUpdatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
