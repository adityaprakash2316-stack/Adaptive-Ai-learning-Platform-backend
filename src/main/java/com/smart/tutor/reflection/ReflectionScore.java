package com.smart.tutor.reflection;

public record ReflectionScore(double value, Band band) {

    private static final double LOW_UPPER_BOUND = 0.4;
    private static final double MEDIUM_UPPER_BOUND = 0.75;

    public ReflectionScore {
        value = Math.max(0.0, Math.min(1.0, value));
    }

    public static ReflectionScore of(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new ReflectionScore(clamped, bandFor(clamped));
    }

    public static ReflectionScore zero() {
        return new ReflectionScore(0.0, Band.LOW);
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
