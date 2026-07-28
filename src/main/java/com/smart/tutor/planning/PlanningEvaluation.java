package com.smart.tutor.planning;

import java.util.Objects;

/**
 * Planning Evaluation (Chapter 9E -- Execution Planning Engine).
 *
 * <p>One scored criterion {@link PlanningFactory} checks a candidate blueprint against -- e.g.
 * whether the upstream strategy confidence was reliable, whether the teaching flow includes
 * both a practice and an assessment stage, whether the flow has enough stages to be a real
 * lesson rather than a fragment. {@link PlanningFactory} folds the list of these into {@link
 * PlanningConfidence#overall()} and turns any unsatisfied criterion into a warning {@code
 * DecisionReason} inside {@link PlanningExplanation}. Not part of {@link PlanningBlueprint}'s
 * own output shape (the brief's OUTPUT section doesn't list it) -- purely an internal working
 * type, mirroring how {@code StrategyEvaluation} supports {@code StrategyRanking} without
 * appearing in {@code StrategyResult} itself.
 */
public record PlanningEvaluation(String criterion, double score, boolean satisfied, String rationale) {

    public PlanningEvaluation {
        Objects.requireNonNull(criterion, "criterion");
        Objects.requireNonNull(rationale, "rationale");
        score = Math.max(0.0, Math.min(1.0, score));
    }
}
