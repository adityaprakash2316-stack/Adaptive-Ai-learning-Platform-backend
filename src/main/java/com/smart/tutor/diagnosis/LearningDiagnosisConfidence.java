package com.smart.tutor.diagnosis;
/**
 * Learning Diagnosis Confidence (Chapter 9C -- Learning Diagnosis Engine).
 *
 * "Confidence of the diagnosis" -- distinct from {@code
 * ReasoningResult#confidence()}, which is the Reasoning Engine's
 * confidence in its own cognitive-state readings. LearningDiagnosisConfidence
 * asks a different question: given how reliable the ReasoningResult
 * this diagnosis was built from was, and how internally consistent the
 * ten classifications derived from it are, how much should a caller
 * trust this particular diagnosis? A diagnosis built from an unreliable
 * ReasoningResult should not, on its own, present as a confident
 * diagnosis.
 */
public record LearningDiagnosisConfidence(
        double overall,
        double sourceReliability,
        double classificationConsistency
) {
    public static final double RELIABLE_THRESHOLD = 0.6;
    public boolean isReliable() {
        return overall >= RELIABLE_THRESHOLD;
    }
}
