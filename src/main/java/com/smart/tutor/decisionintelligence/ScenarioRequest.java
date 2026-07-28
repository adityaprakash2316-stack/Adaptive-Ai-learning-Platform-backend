package com.smart.tutor.decisionintelligence;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ScenarioRequest(String name, Map<String, Double> factorOverrides) {
    public ScenarioRequest {
        Objects.requireNonNull(name, "name");
        factorOverrides = factorOverrides == null ? Map.of() : Map.copyOf(factorOverrides);
    }
}
