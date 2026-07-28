package com.smart.tutor.decisionintelligence;

import java.util.List;
import java.util.Objects;

public record ScenarioComparison(Long studentId, ScenarioResult baseline, List<ScenarioResult> scenarios,
                                  boolean anyScenarioChangesRecommendation) {
    public ScenarioComparison {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(baseline, "baseline");
        scenarios = scenarios == null ? List.of() : List.copyOf(scenarios);
    }
}
