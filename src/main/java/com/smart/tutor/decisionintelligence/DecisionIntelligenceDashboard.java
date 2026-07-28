package com.smart.tutor.decisionintelligence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record DecisionIntelligenceDashboard(int decisionCount, Map<String, Long> actionDistribution,
                                             double averageConfidence, Map<String, Long> confidenceBandDistribution,
                                             LocalDateTime generatedAt) {

    public DecisionIntelligenceDashboard {
        actionDistribution = actionDistribution == null ? Map.of() : Map.copyOf(actionDistribution);
        confidenceBandDistribution = confidenceBandDistribution == null ? Map.of() : Map.copyOf(confidenceBandDistribution);
        Objects.requireNonNull(generatedAt, "generatedAt");
    }
}
