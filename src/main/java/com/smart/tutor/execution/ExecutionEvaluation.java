package com.smart.tutor.execution;

import java.util.Objects;

/**
 * Execution Evaluation (Chapter 9F -- Execution Plan Generator).
 *
 * <p>One scored criterion an execution plan can be checked against -- e.g. whether every {@link
 * ExecutionStage} is represented among the plan's steps, whether the plan ends with a {@code
 * SESSION_COMPLETION} step, whether the plan carries at least one {@link ExecutionCheckpoint}.
 * Mirrors {@code PlanningEvaluation}'s role in Chapter 9E: not part of {@link ExecutionPlan}'s
 * own output shape (the brief's OUTPUT section doesn't list it) -- purely an internal working
 * type for scoring a candidate plan.
 *
 * <p><b>Note on current wiring:</b> {@link ExecutionFactory} shipped in Batch 1 and already
 * computes {@link ExecutionConfidence} and {@link ExecutionExplanation} directly from {@link
 * ExecutionValidation} and a stage-coverage fraction, without building an intermediate list of
 * {@code ExecutionEvaluation} criteria the way {@code PlanningFactory} builds a list of {@code
 * PlanningEvaluation} in Chapter 9E. Per this project's standing instruction to never rewrite a
 * completed module, {@link ExecutionFactory} is left as it is. This type is provided for
 * architectural parity with Chapter 9E and for any future scoring pass -- e.g. a richer
 * confidence model in a later batch -- that wants a reusable scored-criterion shape, rather than
 * as something currently sitting on the Batch 1 assembly call path.
 */
public record ExecutionEvaluation(String criterion, double score, boolean satisfied, String rationale) {

    public ExecutionEvaluation {
        Objects.requireNonNull(criterion, "criterion");
        Objects.requireNonNull(rationale, "rationale");
        score = Math.max(0.0, Math.min(1.0, score));
    }
}
