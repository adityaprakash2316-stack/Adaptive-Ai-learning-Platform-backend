package com.smart.tutor.personalization;

import java.util.Objects;

public record PersonalizationInsight(Type type, String description, String relatedDimension) {

    public PersonalizationInsight {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
    }

    public static PersonalizationInsight of(Type type, String description, String relatedDimension) {
        return new PersonalizationInsight(type, description, relatedDimension);
    }

    public enum Type {
        DOMINANT_LEARNING_STYLE,
        PREFERRED_PACE,
        STUDY_CONSISTENCY,
        REVISION_HABIT,
        MOTIVATION_SIGNAL,
        INTERACTION_PATTERN,
        PROFILE_CONFIDENCE_NOTE
    }
}
