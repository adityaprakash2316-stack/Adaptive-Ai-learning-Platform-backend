package com.smart.tutor.difficulty;

public record DifficultyScore(double value, Band band) {

    private static final double LOW_UPPER_BOUND = 0.4;
    private static final double MEDIUM_UPPER_BOUND = 0.75;

    public DifficultyScore {
        value = Math.max(0.0, Math.min(1.0, value));
    }

    public static DifficultyScore of(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new DifficultyScore(clamped, bandFor(clamped));
    }

    public static DifficultyScore zero() {
        return new DifficultyScore(0.0, Band.LOW);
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
