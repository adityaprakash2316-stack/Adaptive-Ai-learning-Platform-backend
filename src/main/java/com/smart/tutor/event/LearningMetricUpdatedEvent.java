package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by LearningMetricsService each time it recomputes the dashboard
 * metric bundle (learning velocity, retention, improvement index, hint
 * dependency, reasoning growth, consistency, confidence growth, knowledge
 * growth, mastery trend) for a student. Separate from
 * LearningProfileUpdatedEvent -- that one signals the digital-twin entity
 * changed; this one signals the dashboard-facing metrics view changed.
 * They're computed from overlapping data but serve different consumers.
 */
public record LearningMetricUpdatedEvent(
        Long studentId,
        LocalDateTime occurredAt
) {
    public LearningMetricUpdatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
