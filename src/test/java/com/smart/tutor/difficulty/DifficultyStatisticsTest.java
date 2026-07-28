package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyStatisticsTest {

    @Test
    void emptyReturnsZeroedStatistics() {
        DifficultyStatistics statistics = DifficultyStatistics.empty();

        assertThat(statistics.totalProfilesGenerated()).isZero();
        assertThat(statistics.averageChallengeScoreValue()).isZero();
        assertThat(statistics.averageConfidenceValue()).isZero();
        assertThat(statistics.difficultyDistribution()).isEmpty();
        assertThat(statistics.challengeScoreDistribution()).isEmpty();
    }

    @Test
    void recordHoldsProvidedValues() {
        DifficultyStatistics statistics = new DifficultyStatistics(10, 0.55, 0.65,
                Map.of("MODERATE", 6L, "CHALLENGING", 4L), Map.of("MEDIUM", 6L, "HIGH", 4L));

        assertThat(statistics.totalProfilesGenerated()).isEqualTo(10);
        assertThat(statistics.averageChallengeScoreValue()).isEqualTo(0.55);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.65);
        assertThat(statistics.difficultyDistribution()).containsEntry("MODERATE", 6L).containsEntry("CHALLENGING",
                4L);
        assertThat(statistics.challengeScoreDistribution()).containsEntry("MEDIUM", 6L).containsEntry("HIGH", 4L);
    }
}
