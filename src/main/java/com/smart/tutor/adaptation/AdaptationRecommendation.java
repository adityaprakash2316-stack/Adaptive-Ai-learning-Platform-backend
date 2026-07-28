package com.smart.tutor.adaptation;

import java.util.Objects;

/**
 * Adaptation Recommendation (Chapter 10F -- Continuous Adaptation Engine).
 *
 * <p>One actionable suggestion for the next session, paired with the rationale behind it and a
 * priority so a caller can distinguish "must address" from "nice to have" without parsing the
 * message text.
 */
public record AdaptationRecommendation(String message, String rationale, Priority priority) {

    public AdaptationRecommendation {
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(rationale, "rationale");
        Objects.requireNonNull(priority, "priority");
    }

    public static AdaptationRecommendation of(String message, String rationale, Priority priority) {
        return new AdaptationRecommendation(message, rationale, priority);
    }

    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }
}
