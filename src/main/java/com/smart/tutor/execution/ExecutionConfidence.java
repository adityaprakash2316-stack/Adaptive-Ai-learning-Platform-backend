package com.smart.tutor.execution;

/**
 * Execution Confidence (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Confidence that the assembled {@link ExecutionPlan} is a well-formed, executable
 * realization of its source {@code PlanningBlueprint}. {@code overall} is computed by {@link
 * ExecutionFactory} from validation and stage-coverage results; {@code planningConfidence} is
 * carried straight through from the upstream {@code PlanningBlueprint#confidence()#overall()}
 * so a caller can see how much of the execution confidence is inherited versus earned by this
 * chapter; {@code stageCoverage} is the fraction of the five {@link ExecutionStage} constants
 * represented among the plan's steps. Mirrors {@code PlanningConfidence}'s three-part shape,
 * which itself mirrors {@code StrategyConfidence}.
 */
public record ExecutionConfidence(double overall, double planningConfidence, double stageCoverage) {

    public ExecutionConfidence {
        overall = clamp(overall);
        planningConfidence = clamp(planningConfidence);
        stageCoverage = clamp(stageCoverage);
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    /**
     * Matches the 0.6 reliability threshold {@code PlanningConfidence} and {@code
     * StrategyConfidence} both use upstream, so a plan and the blueprint it came from apply the
     * same bar for "reliable".
     */
    public boolean isReliable() {
        return overall >= 0.6;
    }
}
