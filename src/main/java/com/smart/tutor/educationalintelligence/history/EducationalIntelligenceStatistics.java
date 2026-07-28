package com.smart.tutor.educationalintelligence.history;

import java.util.Map;

public record EducationalIntelligenceStatistics(
        long totalProfilesBuilt,
        double averageEducationalScoreValue,
        double averageConfidenceCompletenessRatio,
        Map<String, Long> educationalScoreBandDistribution,
        Map<String, Long> learningReadinessDistribution) {

    public static EducationalIntelligenceStatistics empty() {
        return new EducationalIntelligenceStatistics(0, 0.0, 0.0, Map.of(), Map.of());
    }
}
