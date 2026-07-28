package com.smart.tutor.recommendation;

public record RecommendationConfidence(double value, Band band) {

    private static final double LOW_UPPER_BOUND = 0.4;
    private static final double MEDIUM_UPPER_BOUND = 0.75;

    public RecommendationConfidence {
        value = Math.max(0.0, Math.min(1.0, value));
    }

    public static RecommendationConfidence of(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new RecommendationConfidence(clamped, bandFor(clamped));
    }

    public static RecommendationConfidence zero() {
        return new RecommendationConfidence(0.0, Band.LOW);
    }

    private static Band bandFor(double clamped) {
        if (clamped < LOW_UPPER_BOUND) {
            return Band.LOW;
        }
        if (clamped < MEDIUM_UPPER_BOUND) {
            return Band.MEDIUM;
        }
        return Band.HIGH;
    }

    public enum Band { LOW, MEDIUM, HIGH }
}
