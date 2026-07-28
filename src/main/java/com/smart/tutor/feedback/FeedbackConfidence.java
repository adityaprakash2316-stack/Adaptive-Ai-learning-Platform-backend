package com.smart.tutor.feedback;
/**
 * Feedback Confidence (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Confidence that the assembled {@link FeedbackResult} is a well-grounded read of the current
 * tutoring session -- {@code overall} is computed by {@link FeedbackFactory} from how much
 * evidence backed the reflection ({@code dataCompleteness}, e.g. whether enough responses have
 * been recorded this session to say something meaningful) and how decisively the session's
 * signals agreed with each other ({@code signalAgreement}, e.g. whether accuracy, confidence, and
 * engagement all pointed the same direction rather than pulling in conflicting ones). Mirrors
 * {@code ExecutionConfidence}'s three-part shape from Chapter 9F, which itself mirrors {@code
 * InteractionConfidence}'s reasoning in Chapter 10D.
 */
public record FeedbackConfidence(double overall, double dataCompleteness, double signalAgreement) {
    public FeedbackConfidence {
        overall = clamp(overall);
        dataCompleteness = clamp(dataCompleteness);
        signalAgreement = clamp(signalAgreement);
    }
    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
    /** Matches the 0.6 reliability threshold {@code ExecutionConfidence} and {@code
     * InteractionConfidence} both use, so feedback confidence applies the same bar for
     * "reliable" that every other confidence value type in this codebase does. */
    public boolean isReliable() {
        return overall >= 0.6;
    }
}
