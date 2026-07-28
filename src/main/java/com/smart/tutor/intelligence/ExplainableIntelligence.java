package com.smart.tutor.intelligence;

import java.util.List;
import java.util.Objects;

public record ExplainableIntelligence(String reason, List<String> contributingModules, double confidenceLevel,
                                       List<String> supportingEvidence, List<String> alternativeRecommendations) {

    public ExplainableIntelligence {
        Objects.requireNonNull(reason, "reason");
        contributingModules = contributingModules == null ? List.of() : List.copyOf(contributingModules);
        confidenceLevel = Math.max(0.0, Math.min(1.0, confidenceLevel));
        supportingEvidence = supportingEvidence == null ? List.of() : List.copyOf(supportingEvidence);
        alternativeRecommendations = alternativeRecommendations == null
                ? List.of() : List.copyOf(alternativeRecommendations);
    }
}
