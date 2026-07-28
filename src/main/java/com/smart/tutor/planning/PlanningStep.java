package com.smart.tutor.planning;

import java.util.Objects;

/**
 * Planning Step (Chapter 9E -- Execution Planning Engine).
 *
 * <p>One stage in a {@link PlanningSequence}'s teaching flow -- a position, a {@link
 * StageType}, a short teacher-facing label, and a one-line description of what happens at that
 * stage. Immutable and self-contained; a {@code PlanningStep} never references a student, a
 * session, or anything outside the lesson flow itself, since the blueprint describes lesson
 * flow only (see the chapter brief's "OUTPUT" section).
 */
public record PlanningStep(int order, StageType stage, String label, String description) {

    public PlanningStep {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(description, "description");
        if (order < 1) {
            throw new IllegalArgumentException("order must be >= 1, got " + order);
        }
    }

    /**
     * The catalog of lesson stages a blueprint can be built from. Deliberately generic across
     * strategies -- {@link PlanningAnalyzer} decides which subset and order apply to a given
     * strategy; this enum just names the vocabulary every strategy draws from.
     */
    public enum StageType {
        INTRODUCTION,
        PROBLEM_STATEMENT,
        VISUAL_AID,
        ANIMATED_EXPLANATION,
        CODE_WALKTHROUGH,
        EXAMPLE,
        DEBUGGING_EXERCISE,
        PRACTICE,
        REVISION,
        ASSESSMENT,
        FEEDBACK,
        REVIEW,
        CONCEPT_TRANSITION
    }
}
