package com.smart.tutor.interaction;

import java.util.Objects;

/**
 * Interaction Confidence (Chapter 10D -- Student Interaction Engine).
 *
 * <p>"Confidence Level" -- named explicitly in the chapter brief's EVALUATE section, separately
 * from the plain numeric scores in CALCULATE -- gets its own value type rather than reusing
 * {@link InteractionScore}, because a confidence signal in this chapter can come from two
 * genuinely different sources, and {@link InteractionExplanation} needs to know which one it was
 * looking at:
 *
 * <ul>
 *   <li>{@link Source#SELF_REPORTED} -- the student directly supplied a confidence value (see
 *       {@code InteractionContext#selfReportedConfidence()}), e.g. from a "how sure are you?"
 *       widget alongside the answer input.
 *   <li>{@link Source#INFERRED} -- no self-report was supplied, so {@link InteractionAnalyzer}
 *       derived a confidence estimate structurally, from response time and correctness alone.
 * </ul>
 *
 * <p>{@link #level()} mirrors {@link InteractionScore.ScoreBand} in spirit but is named LOW /
 * MEDIUM / HIGH against confidence-specific thresholds rather than the score bands' own, since a
 * "medium confidence" line and a "medium score" line have no reason to sit at the same value.
 */
public record InteractionConfidence(double value, ConfidenceLevel level, Source source) {

    private static final double LOW_UPPER_BOUND = 0.35;
    private static final double MEDIUM_UPPER_BOUND = 0.7;

    public InteractionConfidence {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(source, "source");
        if (value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException("value must be within [0.0, 1.0], got " + value);
        }
    }

    /** Builds an {@link InteractionConfidence} from a student-supplied value -- used whenever
     * {@code InteractionContext#selfReportedConfidence()} is non-null. */
    public static InteractionConfidence selfReported(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new InteractionConfidence(clamped, levelFor(clamped), Source.SELF_REPORTED);
    }

    /** Builds an {@link InteractionConfidence} structurally inferred by {@link
     * InteractionAnalyzer} -- used whenever no self-report was supplied. */
    public static InteractionConfidence inferred(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new InteractionConfidence(clamped, levelFor(clamped), Source.INFERRED);
    }

    private static ConfidenceLevel levelFor(double clamped) {
        if (clamped < LOW_UPPER_BOUND) {
            return ConfidenceLevel.LOW;
        }
        if (clamped < MEDIUM_UPPER_BOUND) {
            return ConfidenceLevel.MEDIUM;
        }
        return ConfidenceLevel.HIGH;
    }

    public enum ConfidenceLevel {
        LOW,
        MEDIUM,
        HIGH
    }

    /** Where a given {@link InteractionConfidence} value came from -- see class-level docs. */
    public enum Source {
        SELF_REPORTED,
        INFERRED
    }
}
