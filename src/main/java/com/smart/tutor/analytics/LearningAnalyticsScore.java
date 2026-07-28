package com.smart.tutor.analytics;

public record LearningAnalyticsScore(double value, Band band) {

    private static final double LOW_UPPER_BOUND = 0.4;
    private static final double MEDIUM_UPPER_BOUND = 0.75;

    public LearningAnalyticsScore {
        value = Math.max(0.0, Math.min(1.0, value));
    }

    public static LearningAnalyticsScore of(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new LearningAnalyticsScore(clamped, bandFor(clamped));
    }

    public static LearningAnalyticsScore zero() {
        return new LearningAnalyticsScore(0.0, Band.LOW);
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
