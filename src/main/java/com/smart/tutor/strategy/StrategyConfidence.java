package com.smart.tutor.strategy;
/**
 * Strategy Confidence (Chapter 9D -- Strategy Selection Engine).
 *
 * "Calculates confidence for the selected strategy" -- distinct from
 * {@code LearningDiagnosisConfidence}, which is how much to trust the
 * diagnosis itself. StrategyConfidence asks a different question: given
 * how reliable the source diagnosis was, and how clearly the winning
 * strategy beat its closest alternative, how much should a caller trust
 * this particular strategy selection? A close race between the top two
 * candidates should read as lower confidence even if the diagnosis
 * itself was highly reliable -- the diagnosis being trustworthy doesn't
 * make an ambiguous strategy pick any less ambiguous.
 */
public record StrategyConfidence(double overall, double diagnosisReliability, double rankingMargin) {
    public static final double RELIABLE_THRESHOLD = 0.6;

    /** Convenience constructor for callers that only have a single blended confidence value
     * (e.g. a request DTO that doesn't separately carry diagnosis reliability or ranking
     * margin) -- treats {@code overall} as the value for all three components. */
    public StrategyConfidence(double overall) {
        this(overall, overall, overall);
    }

    public boolean isReliable() {
        return overall >= RELIABLE_THRESHOLD;
    }
}
