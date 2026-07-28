package com.smart.tutor.analytics;

import java.util.Map;

public record AnalyticsStatistics(
        long totalReportsGenerated,
        double averageMasteryScore,
        double averageEngagementScore,
        double averageAccuracyScore,
        double averageLearningVelocity,
        Map<String, Long> masteryBandDistribution) {

    public static AnalyticsStatistics empty() {
        return new AnalyticsStatistics(0, 0.0, 0.0, 0.0, 0.0, Map.of());
    }
}
