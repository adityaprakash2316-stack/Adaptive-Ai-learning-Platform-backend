package com.smart.tutor.execution;

import java.util.Objects;

/**
 * Execution Stage (Chapter 9F -- Execution Plan Generator).
 *
 * <p>The five macro phases a tutoring session moves through, in the order {@link
 * ExecutionSequenceBuilder} orders every {@link ExecutionStep} by. Coarser than {@link
 * ExecutionAction} deliberately: several actions share one stage (e.g. {@code
 * CONCEPT_EXPLANATION}, {@code TEACHING_METHOD}, and {@code EXAMPLE} are all {@code
 * INSTRUCTION}), so downstream consumers can reason about "which part of the session is this
 * step in" without switching on all twelve {@link ExecutionAction} constants themselves.
 *
 * <p>{@link #of(ExecutionAction)} is the single source of truth for the action-to-stage mapping
 * -- {@link ExecutionStepGenerator} calls it once per generated step rather than re-deriving the
 * mapping itself, keeping the mapping in exactly one place.
 */
public enum ExecutionStage {
    OPENING,
    INSTRUCTION,
    PRACTICE,
    ASSESSMENT,
    CLOSING;

    /**
     * The stage a given {@link ExecutionAction} belongs to. Every constant in {@link
     * ExecutionAction} is covered explicitly (no default branch), so adding a new action without
     * updating this mapping is a compile error rather than a silent misclassification.
     */
    public static ExecutionStage of(ExecutionAction action) {
        Objects.requireNonNull(action, "action");
        return switch (action) {
            case INTRODUCTION -> OPENING;
            case CONCEPT_EXPLANATION, TEACHING_METHOD, EXAMPLE -> INSTRUCTION;
            case PRACTICE, DIFFICULTY_PROGRESSION -> PRACTICE;
            case KNOWLEDGE_CHECK, REVISION, MINI_ASSESSMENT, CONFIDENCE_CHECK -> ASSESSMENT;
            case FEEDBACK_CHECKPOINT, SESSION_COMPLETION -> CLOSING;
        };
    }
}
