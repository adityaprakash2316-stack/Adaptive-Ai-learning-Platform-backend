package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by FeatureExtractorService every time a single StudentBehavior row
 * is converted into a normalized {@code FeatureVector}. This is Phase 2's
 * feature-engineering prep (see roadmap Chapter 5) -- the event carries no
 * model output, just a fact: "this row now has a numeric representation
 * ready for a future feature store / training pipeline."
 */
public record FeatureExtractedEvent(
        Long studentId,
        Long behaviorId,
        int featureCount,
        LocalDateTime occurredAt
) {
    public FeatureExtractedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
