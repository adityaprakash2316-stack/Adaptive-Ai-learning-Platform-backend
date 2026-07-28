package com.smart.tutor.core;

public record Score(double value, Band band) {

    public Score {
        value = BandClassifier.clamp01(value);
    }

    public static Score of(double rawValue) {
        double clamped = BandClassifier.clamp01(rawValue);
        return new Score(clamped, BandClassifier.classify(clamped));
    }

    public static Score zero() {
        return new Score(0.0, Band.LOW);
    }
}
