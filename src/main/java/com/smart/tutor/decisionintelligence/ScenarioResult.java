package com.smart.tutor.decisionintelligence;

import java.util.List;
import java.util.Objects;

public record ScenarioResult(String scenarioName, Decision decision) {
    public ScenarioResult {
        Objects.requireNonNull(scenarioName, "scenarioName");
        Objects.requireNonNull(decision, "decision");
    }
}
