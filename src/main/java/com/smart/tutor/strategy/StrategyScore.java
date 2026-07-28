package com.smart.tutor.strategy;
/**
 * Strategy Score (Chapter 9D -- Strategy Selection Engine).
 *
 * The breakdown behind one {@link StrategyEvaluation}'s {@code overall}
 * number, computed uniformly by {@link StrategyAnalyzer} for every
 * candidate: {@code diagnosisFit} is the strategy-specific score its own
 * {@link TeachingStrategy#score} implementation returned; {@code
 * confidenceFactor} and {@code consistencyFactor} are the same two
 * diagnosis-wide readings ("Confidence", "Consistency" from the chapter
 * brief's evaluation-criteria list) applied identically to every
 * candidate, so a strategy is never rewarded or penalized relative to
 * its peers for something that isn't about the strategy at all -- an
 * unreliable diagnosis should pull every candidate's overall score down
 * together, not just one.
 */
public record StrategyScore(double overall, double diagnosisFit, double confidenceFactor, double consistencyFactor) {
}
