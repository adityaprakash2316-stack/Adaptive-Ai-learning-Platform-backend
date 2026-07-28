package com.smart.tutor.strategy;
/**
 * Strategy Evaluation (Chapter 9D -- Strategy Selection Engine).
 *
 * "Strategy Evaluation" from the chapter brief's HIGH LEVEL ARCHITECTURE
 * diagram -- one candidate {@link StrategyType}'s {@link StrategyScore}
 * plus the one-line rationale its {@link TeachingStrategy} implementation
 * produced. {@link StrategyAnalyzer} produces one of these per candidate
 * strategy bean; {@link StrategySelector} sorts a list of these into a
 * {@link StrategyRanking}.
 */
public record StrategyEvaluation(StrategyType strategyType, StrategyScore score, String rationale) {
}
