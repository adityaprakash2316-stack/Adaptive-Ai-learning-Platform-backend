package com.smart.tutor.interaction;

/**
 * Interaction Score (Chapter 10D -- Student Interaction Engine).
 *
 * <p>The single scalar value type backing every one of the five numeric scores the chapter
 * brief's CALCULATE section names -- Interaction Score, Accuracy Score, Engagement Score,
 * Participation Score, and Completion Score. (Confidence Score is the one exception: it gets its
 * own richer value type, {@link InteractionConfidence}, since -- unlike the other five -- the
 * brief's EVALUATE section calls out "Confidence Level" as a first-class evaluated signal in its
 * own right, not merely a derived number.)
 *
 * <p>Always clamped to {@code [0.0, 1.0]} at construction via {@link #of(double)} rather than
 * trusting callers to pass an already-valid value -- {@link InteractionAnalyzer} computes these
 * from several independent signals (response presence, correctness, timing) that could otherwise
 * combine to something outside the valid range. {@link #band()} turns the raw value into one of
 * three qualitative {@link ScoreBand} levels, giving {@link InteractionSummary} and {@link
 * InteractionExplanation} a human-readable label without re-deriving thresholds themselves.
 */
public record InteractionScore(double value, ScoreBand band) {

    private static final double LOW_UPPER_BOUND = 0.4;
    private static final double MEDIUM_UPPER_BOUND = 0.75;

    public InteractionScore {
        if (value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException("value must be within [0.0, 1.0], got " + value);
        }
    }

    /** Clamps {@code rawValue} into {@code [0.0, 1.0]} and derives {@link #band()} from the
     * clamped result -- the single call site every score-producing method in {@link
     * InteractionAnalyzer} is expected to use, so no caller has to remember to clamp or band a
     * value itself. */
    public static InteractionScore of(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new InteractionScore(clamped, bandFor(clamped));
    }

    public static InteractionScore zero() {
        return new InteractionScore(0.0, ScoreBand.LOW);
    }

    private static ScoreBand bandFor(double clamped) {
        if (clamped < LOW_UPPER_BOUND) {
            return ScoreBand.LOW;
        }
        if (clamped < MEDIUM_UPPER_BOUND) {
            return ScoreBand.MEDIUM;
        }
        return ScoreBand.HIGH;
    }

    /** The three qualitative bands any {@link InteractionScore} value falls into. Thresholds
     * ({@code 0.4}, {@code 0.75}) are this chapter's own documented default, flagged for
     * verification against real interaction data once it exists -- the same graceful-default
     * posture {@code LessonManager#actionToLessonType}'s fallback took in Chapter 10C. */
    public enum ScoreBand {
        LOW,
        MEDIUM,
        HIGH
    }
}
