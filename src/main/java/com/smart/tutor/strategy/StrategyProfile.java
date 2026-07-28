package com.smart.tutor.strategy;
import java.util.List;
/**
 * Strategy Profile (Chapter 9D -- Strategy Selection Engine).
 *
 * {@link StrategyAnalyzer}'s output: every candidate {@link
 * TeachingStrategy} bean, evaluated against one {@link StrategyContext},
 * in no particular order -- the Chapter 9D counterpart to {@code
 * LearningDiagnosisProfile} being Chapter 9C's analyzed intermediate
 * representation. Contains no ranking or selection of its own; {@link
 * StrategySelector} is the only class that turns this into a {@link
 * StrategyRanking}, keeping "evaluate every candidate" and "pick the
 * best one" as two separately-owned, independently-testable steps.
 */
public record StrategyProfile(List<StrategyEvaluation> evaluations) {
    public StrategyProfile {
        evaluations = List.copyOf(evaluations);
    }
}
