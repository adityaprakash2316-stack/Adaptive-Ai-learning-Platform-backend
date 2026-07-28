package com.smart.tutor.personalization;

import java.util.Map;

public record PersonalizationStatistics(
        long totalProfilesGenerated,
        double averageConfidenceValue,
        Map<String, Long> learningStyleDistribution,
        Map<String, Long> preferredPaceDistribution) {

    public static PersonalizationStatistics empty() {
        return new PersonalizationStatistics(0, 0.0, Map.of(), Map.of());
    }
}
