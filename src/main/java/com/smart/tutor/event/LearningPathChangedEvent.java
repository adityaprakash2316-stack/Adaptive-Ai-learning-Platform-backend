package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired when LearningPathService recommends a different next concept than
 * the one the student was just working on -- i.e. the path actually
 * changed, not every time the endpoint is polled.
 */
public record LearningPathChangedEvent(
        Long studentId,
        Long previousConceptId,
        Long recommendedConceptId,
        LocalDateTime occurredAt
) {
    public LearningPathChangedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
