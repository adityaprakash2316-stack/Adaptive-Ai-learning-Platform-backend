package com.smart.tutor.core;

public record Confidence(double value, Band band) {

    public Confidence {
        value = BandClassifier.clamp01(value);
    }

    public static Confidence of(double rawValue) {
        double clamped = BandClassifier.clamp01(rawValue);
        return new Confidence(clamped, BandClassifier.classify(clamped));
    }

    public static Confidence zero() {
        return new Confidence(0.0, Band.LOW);
    }
}
