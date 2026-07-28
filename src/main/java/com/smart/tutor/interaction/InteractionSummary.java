package com.smart.tutor.interaction;

import java.util.Objects;

/**
 * Interaction Summary (Chapter 10D -- Student Interaction Engine).
 *
 * <p>A short, student-facing-safe headline describing one evaluated interaction -- e.g.
 * "Correct answer, high confidence, answered promptly" -- built by {@link InteractionManager}
 * from an {@link InteractionEvaluation} once {@link InteractionAnalyzer} has produced it. Carried
 * on {@link InteractionResult} specifically so a future Chapter 10E (Feedback &amp; Reflection
 * Engine) has a ready-made, already-worded description of what just happened to build on, rather
 * than having to re-derive one from the raw scores itself.
 *
 * <p>Distinct from {@link InteractionExplanation}: this is a one-line, presentation-oriented
 * headline; {@link InteractionExplanation} is the longer, factor-by-factor reasoning behind it.
 * {@link #headline()} is always non-empty; {@link #keyObservation()} is an optional second detail
 * (e.g. a streak or timing note) that {@link InteractionManager} may leave {@code null} when there
 * is nothing beyond the headline worth surfacing.
 */
public record InteractionSummary(String headline, String keyObservation) {

    public InteractionSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
    }

    public static InteractionSummary of(String headline) {
        return new InteractionSummary(headline, null);
    }

    public static InteractionSummary of(String headline, String keyObservation) {
        return new InteractionSummary(headline, keyObservation);
    }
}
