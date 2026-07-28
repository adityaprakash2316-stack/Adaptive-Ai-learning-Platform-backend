package com.smart.tutor.recommendation;

import java.util.Map;

public record RecommendationStatistics(
        long totalRecommendationsGenerated,
        double averageScoreValue,
        double averageConfidenceValue,
        Map<String, Long> priorityDistribution) {

    public static RecommendationStatistics empty() {
        return new RecommendationStatistics(0, 0.0, 0.0, Map.of());
    }
}
