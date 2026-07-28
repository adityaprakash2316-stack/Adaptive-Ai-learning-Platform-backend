package com.smart.tutor.decisionintelligence;

import java.util.Objects;

public record DecisionConfidence(double score, Band band, double contextCompleteness, double topActionMargin,
                                  double predictionConfidence) {

    public DecisionConfidence {
        score = Math.max(0.0, Math.min(1.0, score));
        Objects.requireNonNull(band, "band");
    }

    public enum Band { HIGH, MEDIUM, LOW }

    public static Band bandFor(double score) {
        if (score >= 0.7) return Band.HIGH;
        if (score >= 0.45) return Band.MEDIUM;
        return Band.LOW;
    }
}
