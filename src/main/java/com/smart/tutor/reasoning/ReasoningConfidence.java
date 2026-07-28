package com.smart.tutor.reasoning;

/**
 * Reasoning Confidence (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * "Confidence that the reasoning is correct" -- distinct from {@code
 * DecisionContext#getPredictionConfidence()}, which is the Prediction
 * Engine's confidence in its own mastery/difficulty numbers.
 * ReasoningConfidence asks a different question: given how much of the
 * DecisionContext was actually populated, and how internally consistent
 * the signals that WERE present were, how much should a caller trust
 * the {@link ReasoningProfile} this chapter derived from them? A
 * confident prediction sitting inside an otherwise sparse
 * DecisionContext should not, on its own, imply a confident piece of
 * reasoning.
 */
public record ReasoningConfidence(
        double overall,
        double dataCompleteness,
        double signalConsistency,
        double predictionReliability
) {
    public static final double RELIABLE_THRESHOLD = 0.6;
    public boolean isReliable() {
        return overall >= RELIABLE_THRESHOLD;
    }
}
