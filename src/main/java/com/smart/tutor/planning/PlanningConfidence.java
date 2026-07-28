package com.smart.tutor.planning;

/**
 * Planning Confidence (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Confidence that the assembled {@link PlanningBlueprint} is an appropriate lesson flow for
 * the selected strategy. {@code overall} is the average of every {@link PlanningEvaluation}
 * score {@link PlanningFactory} computed; {@code strategyConfidence} is carried straight
 * through from the upstream {@code StrategyResult} (via {@link PlanningContext}) so a caller
 * can see how much of the planning confidence is inherited versus earned by this chapter;
 * {@code sequenceCompleteness} is the fraction of {practice, assessment} stages present in the
 * teaching flow. Mirrors {@code StrategyConfidence}'s three-part shape.
 */
public record PlanningConfidence(double overall, double strategyConfidence, double sequenceCompleteness) {

    public PlanningConfidence {
        overall = clamp(overall);
        strategyConfidence = clamp(strategyConfidence);
        sequenceCompleteness = clamp(sequenceCompleteness);
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    /**
     * Matches the 0.6 reliability threshold {@code StrategyConfidence} uses upstream (see
     * {@code StrategyFactoryTest#buildFlagsLowOverallConfidenceAsWarning}), so a blueprint and
     * the strategy it came from apply the same bar for "reliable".
     */
    public boolean isReliable() {
        return overall >= 0.6;
    }
}
