package com.smart.tutor.personalization;

import java.util.Objects;

public record PersonalizationPreference(Dimension dimension, String value, PersonalizationConfidence confidence,
                                         String rationale) {

    public PersonalizationPreference {
        Objects.requireNonNull(dimension, "dimension");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(rationale, "rationale");
    }

    public static PersonalizationPreference of(Dimension dimension, String value, PersonalizationConfidence confidence,
                                                String rationale) {
        return new PersonalizationPreference(dimension, value, confidence, rationale);
    }

    public enum Dimension {
        LEARNING_STYLE,
        PACE,
        SESSION_DURATION,
        DIFFICULTY,
        EXPLANATION_STYLE,
        EXAMPLE_TYPE,
        REVISION_FREQUENCY,
        ASSESSMENT_STYLE,
        INTERACTION_STYLE,
        MOTIVATION_PATTERN
    }
}
