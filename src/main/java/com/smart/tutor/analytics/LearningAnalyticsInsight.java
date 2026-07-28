package com.smart.tutor.analytics;

import java.util.Objects;

public record LearningAnalyticsInsight(Type type, String description, String relatedConcept) {

    public LearningAnalyticsInsight {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
    }

    public static LearningAnalyticsInsight of(Type type, String description, String relatedConcept) {
        return new LearningAnalyticsInsight(type, description, relatedConcept);
    }

    public enum Type {
        STRONGEST_TOPIC,
        WEAKEST_TOPIC,
        FASTEST_LEARNING_AREA,
        SLOWEST_LEARNING_AREA,
        MOST_IMPROVED_TOPIC,
        TOPIC_NEEDING_REVISION,
        LONG_TERM_PROGRESS,
        LEARNING_PATTERN_SUMMARY
    }
}
