package com.smart.tutor.learningpath;

import java.util.Objects;

public record LearningPathStep(int stepOrder, String conceptName, boolean prerequisiteSatisfied,
                                String stepStatus) {

    public LearningPathStep {
        Objects.requireNonNull(conceptName, "conceptName");
        Objects.requireNonNull(stepStatus, "stepStatus");
        if (conceptName.isBlank()) {
            throw new IllegalArgumentException("conceptName must not be blank");
        }
        if (stepOrder < 1) {
            throw new IllegalArgumentException("stepOrder must be >= 1");
        }
    }

    public static LearningPathStep of(int stepOrder, String conceptName, boolean prerequisiteSatisfied,
                                       String stepStatus) {
        return new LearningPathStep(stepOrder, conceptName, prerequisiteSatisfied, stepStatus);
    }
}
