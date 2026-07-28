package com.smart.tutor.reflection;

import java.util.Objects;

public record ReflectionInsight(Type type, String description, String relatedDimension) {

    public ReflectionInsight {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
    }

    public static ReflectionInsight of(Type type, String description, String relatedDimension) {
        return new ReflectionInsight(type, description, relatedDimension);
    }

    public enum Type {
        DECISION_QUALITY_NOTE,
        RECOMMENDATION_EFFECTIVENESS,
        DIFFICULTY_EFFECTIVENESS,
        LEARNING_PATH_EFFECTIVENESS,
        GOAL_ACHIEVEMENT,
        LEARNING_IMPROVEMENT,
        RETENTION,
        KNOWLEDGE_GROWTH,
        CONFIDENCE_GROWTH,
        ENGAGEMENT_GROWTH,
        SESSION_CONSISTENCY,
        LEARNING_VELOCITY_IMPROVEMENT
    }
}
