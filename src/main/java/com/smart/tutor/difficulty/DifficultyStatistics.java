package com.smart.tutor.difficulty;

import java.util.Map;

public record DifficultyStatistics(
        long totalProfilesGenerated,
        double averageChallengeScoreValue,
        double averageConfidenceValue,
        Map<String, Long> difficultyDistribution,
        Map<String, Long> challengeScoreDistribution) {

    public static DifficultyStatistics empty() {
        return new DifficultyStatistics(0, 0.0, 0.0, Map.of(), Map.of());
    }
}
