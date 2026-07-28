package com.smart.tutor.personalization;

public record PersonalizationConfidence(double value, Band band) {

    private static final double LOW_UPPER_BOUND = 0.4;
    private static final double MEDIUM_UPPER_BOUND = 0.75;

    public PersonalizationConfidence {
        value = Math.max(0.0, Math.min(1.0, value));
    }

    public static PersonalizationConfidence of(double rawValue) {
        double clamped = Math.max(0.0, Math.min(1.0, rawValue));
        return new PersonalizationConfidence(clamped, bandFor(clamped));
    }

    public static PersonalizationConfidence zero() {
        return new PersonalizationConfidence(0.0, Band.LOW);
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
