package com.smart.tutor.decisionintelligence;

import java.util.Objects;

public record DecisionFactor(String name, double value, double weight, String source) {

    public DecisionFactor {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(source, "source");
        value = Math.max(0.0, Math.min(1.0, value));
        weight = Math.max(0.0, Math.min(1.0, weight));
    }

    public double contribution() {
        return value * weight;
    }
}
