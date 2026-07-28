package com.smart.tutor.execution;

import java.util.List;
import java.util.Objects;

/**
 * Execution Step (Chapter 9F -- Execution Plan Generator).
 *
 * <p>One detailed tutoring instruction inside an {@link ExecutionPlan} -- the atomic unit the
 * Adaptive Tutor (Chapter 10A) will later carry out. Carries every field the chapter brief's
 * "Every execution step should have" list names: {@link #stepNumber()} (Step Number), {@link
 * #action()} (Step Type -- see {@link ExecutionAction}'s javadoc for why the field is named
 * {@code action}), {@link #description()}, {@link #objective()}, {@link #expectedOutcome()},
 * {@link #estimatedDurationMinutes()} (Estimated Duration), {@link #dependencies()}, and {@link
 * #priority()}. {@link #stage()} is an addition beyond that list -- the {@link ExecutionStage}
 * {@link #action()} maps to via {@link ExecutionStage#of(ExecutionAction)} -- carried on the
 * step itself so {@link ExecutionSequenceBuilder} can order and group steps without recomputing
 * the mapping on every read.
 *
 * <p>Immutable and self-contained, mirroring {@code PlanningStep}: an {@code ExecutionStep}
 * never references a student, session, or blueprint directly -- that context lives on {@link
 * ExecutionPlan} itself.
 */
public record ExecutionStep(
        int stepNumber,
        ExecutionAction action,
        ExecutionStage stage,
        String description,
        String objective,
        String expectedOutcome,
        int estimatedDurationMinutes,
        List<Integer> dependencies,
        Priority priority) {

    public ExecutionStep {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(objective, "objective");
        Objects.requireNonNull(expectedOutcome, "expectedOutcome");
        Objects.requireNonNull(priority, "priority");
        dependencies = dependencies == null ? List.of() : List.copyOf(dependencies);
        if (stepNumber < 1) {
            throw new IllegalArgumentException("stepNumber must be >= 1, got " + stepNumber);
        }
        if (estimatedDurationMinutes < 0) {
            throw new IllegalArgumentException("estimatedDurationMinutes must be >= 0");
        }
    }

    /**
     * How critical this step is to the lesson's success -- e.g. used by the Adaptive Tutor to
     * decide whether a step can be skipped under time pressure. Nested here rather than as a
     * top-level file, mirroring {@code PlanningStep.StageType}'s own nested-enum convention for
     * an enum that only ever appears as one record's field type.
     */
    public enum Priority {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}
