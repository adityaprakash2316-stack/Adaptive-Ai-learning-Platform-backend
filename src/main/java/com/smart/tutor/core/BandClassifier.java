package com.smart.tutor.core;

public final class BandClassifier {

    public static final double LOW_UPPER_BOUND = 0.4;
    public static final double MEDIUM_UPPER_BOUND = 0.75;

    private BandClassifier() {
    }

    public static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public static Band classify(double clampedValue) {
        if (clampedValue < LOW_UPPER_BOUND) {
            return Band.LOW;
        }
        if (clampedValue < MEDIUM_UPPER_BOUND) {
            return Band.MEDIUM;
        }
        return Band.HIGH;
    }
}
