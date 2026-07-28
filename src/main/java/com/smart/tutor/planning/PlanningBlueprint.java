package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Planning Blueprint (Chapter 9E -- Execution Planning Engine).
 *
 * <p>The one and only output of this chapter (see the brief's OUTPUT section). Describes a
 * reusable teaching plan -- lesson flow, difficulty progression, and the position of the
 * practice/assessment/revision stages within that flow -- for the strategy {@link
 * PlanningContext} was built from. Never executes the lesson, never talks to the student,
 * never generates a quiz or a hint; those are explicitly out of scope for this chapter and
 * belong to whatever consumes this record downstream (Chapter 9F's Execution Plan Generator,
 * per the brief).
 *
 * <p>{@code practicePosition}, {@code assessmentPosition}, and {@code revisionPosition} are
 * nullable 1-based indices into {@link #teachingFlow()} -- {@code null} when the flow for this
 * strategy doesn't include that stage at all (e.g. {@code REVISION} is absent from the Visual
 * Learning example in the brief).
 */
public record PlanningBlueprint(
        String blueprintId,
        Long studentId,
        Long sessionId,
        String strategyId,
        StrategyType selectedStrategy,
        PlanningConfidence confidence,
        PlanningSequence teachingFlow,
        PlanningProfile.DifficultyProgression difficultyProgression,
        Integer practicePosition,
        Integer assessmentPosition,
        Integer revisionPosition,
        PlanningSummary teacherSummary,
        PlanningExplanation explanation,
        LocalDateTime createdAt) {

    public PlanningBlueprint {
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(selectedStrategy, "selectedStrategy");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(teachingFlow, "teachingFlow");
        Objects.requireNonNull(difficultyProgression, "difficultyProgression");
        Objects.requireNonNull(teacherSummary, "teacherSummary");
        Objects.requireNonNull(explanation, "explanation");
        Objects.requireNonNull(createdAt, "createdAt");
    }
}
