package com.smart.tutor.execution;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Execution Plan (Chapter 9F -- Execution Plan Generator).
 *
 * <p>The one and only output of this chapter (see the brief's OUTPUT section). Every tutoring
 * action that should be performed later by the Adaptive Tutor (Chapter 10A), fully sequenced
 * and validated -- but never executed, never shown to a student, and never itself generating a
 * quiz, hint, or conversational response. Those are explicitly out of scope for this chapter
 * per the brief's IMPORTANT section.
 *
 * <p>Carries every field the brief's OUTPUT section names -- {@link #executionPlanId()},
 * {@link #blueprintId()} (Planning Blueprint ID), {@link #steps()} (Ordered Execution Steps),
 * {@link #confidence()}, {@link #summary()}, {@link #explanation()}, {@link #validation()}
 * (Validation Result), {@link #estimatedSessionDurationMinutes()}, {@link #studentId()}, {@link
 * #sessionId()}, and {@link #generatedAt()} (Generated Timestamp) -- plus {@link #checkpoints()},
 * an addition beyond that list: the subset of {@link #steps()} {@link ExecutionCheckpoint} was
 * built for, surfaced here because the Adaptive Tutor needs to know where the evaluation points
 * are without re-deriving them from {@link #steps()} on every read.
 */
public record ExecutionPlan(
        String executionPlanId,
        String blueprintId,
        Long studentId,
        Long sessionId,
        List<ExecutionStep> steps,
        List<ExecutionCheckpoint> checkpoints,
        ExecutionConfidence confidence,
        ExecutionSummary summary,
        ExecutionExplanation explanation,
        ExecutionValidation validation,
        int estimatedSessionDurationMinutes,
        LocalDateTime generatedAt) {

    public ExecutionPlan {
        Objects.requireNonNull(executionPlanId, "executionPlanId");
        Objects.requireNonNull(blueprintId, "blueprintId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(summary, "summary");
        Objects.requireNonNull(explanation, "explanation");
        Objects.requireNonNull(validation, "validation");
        Objects.requireNonNull(generatedAt, "generatedAt");
        steps = steps == null ? List.of() : List.copyOf(steps);
        checkpoints = checkpoints == null ? List.of() : List.copyOf(checkpoints);
        if (estimatedSessionDurationMinutes < 0) {
            throw new IllegalArgumentException("estimatedSessionDurationMinutes must be >= 0");
        }
    }
}
