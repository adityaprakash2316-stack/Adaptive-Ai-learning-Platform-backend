package com.smart.tutor.execution;

import java.util.Objects;
import java.util.Optional;

/**
 * Execution Checkpoint (Chapter 9F -- Execution Plan Generator).
 *
 * <p>"Defines important evaluation points during execution" (chapter brief's RESPONSIBILITIES
 * section) -- a marker attached to a specific {@link ExecutionStep} where the Adaptive Tutor
 * should evaluate the student's state before continuing. Not every step is a checkpoint; only
 * the four {@link ExecutionAction} constants that are inherently evaluative are ({@link
 * CheckpointType}'s four constants map onto {@code KNOWLEDGE_CHECK}, {@code MINI_ASSESSMENT},
 * {@code CONFIDENCE_CHECK}, and {@code FEEDBACK_CHECKPOINT} respectively).
 *
 * <p>{@link #forStep(ExecutionStep)} is the single source of truth for which steps become
 * checkpoints -- {@link ExecutionSequenceBuilder} calls it once per ordered step rather than
 * re-deriving checkpoint-worthiness itself, the same "one extraction point" discipline {@code
 * PlanningSequence#positionOf} follows in Chapter 9E.
 */
public record ExecutionCheckpoint(int stepNumber, CheckpointType type, String description, boolean blocking) {

    public ExecutionCheckpoint {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
        if (stepNumber < 1) {
            throw new IllegalArgumentException("stepNumber must be >= 1, got " + stepNumber);
        }
    }

    /**
     * Builds a checkpoint for {@code step} if its {@link ExecutionAction} is evaluative, empty
     * otherwise. {@code blocking} is {@code true} for {@code MINI_ASSESSMENT} and {@code
     * FEEDBACK_CHECKPOINT} (the Adaptive Tutor should wait for a response before continuing) and
     * {@code false} for {@code KNOWLEDGE_CHECK} and {@code CONFIDENCE_CHECK} (lighter-weight,
     * non-blocking pulse checks).
     */
    public static Optional<ExecutionCheckpoint> forStep(ExecutionStep step) {
        Objects.requireNonNull(step, "step");
        return switch (step.action()) {
            case KNOWLEDGE_CHECK -> Optional.of(new ExecutionCheckpoint(
                    step.stepNumber(), CheckpointType.KNOWLEDGE_CHECK, step.description(), false));
            case MINI_ASSESSMENT -> Optional.of(new ExecutionCheckpoint(
                    step.stepNumber(), CheckpointType.MINI_ASSESSMENT, step.description(), true));
            case CONFIDENCE_CHECK -> Optional.of(new ExecutionCheckpoint(
                    step.stepNumber(), CheckpointType.CONFIDENCE_CHECK, step.description(), false));
            case FEEDBACK_CHECKPOINT -> Optional.of(new ExecutionCheckpoint(
                    step.stepNumber(), CheckpointType.FEEDBACK_CHECKPOINT, step.description(), true));
            default -> Optional.empty();
        };
    }

    public enum CheckpointType {
        KNOWLEDGE_CHECK,
        MINI_ASSESSMENT,
        CONFIDENCE_CHECK,
        FEEDBACK_CHECKPOINT
    }
}
