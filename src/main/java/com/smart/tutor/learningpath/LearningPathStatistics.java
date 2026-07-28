package com.smart.tutor.learningpath;

import java.util.Map;

public record LearningPathStatistics(
        long totalPathsGenerated,
        double averageGoalCount,
        double averageMilestoneCount,
        Map<String, Long> primaryGoalTypeDistribution) {

    public static LearningPathStatistics empty() {
        return new LearningPathStatistics(0, 0.0, 0.0, Map.of());
    }
}
