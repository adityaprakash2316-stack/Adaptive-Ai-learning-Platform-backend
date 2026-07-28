package com.smart.tutor.difficulty;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyMetricsTest {

    private DifficultyRecommendation recommendation(double challengeScore, double confidence,
                                                      DifficultyAdjustment.Direction... directions) {
        List<DifficultyAdjustment> adjustments = java.util.Arrays.stream(directions)
                .map(direction -> DifficultyAdjustment.of(DifficultyAdjustment.Source.LEARNING_PACE, direction, 0.5,
                        "reason"))
                .toList();
        return DifficultyRecommendation.of(DifficultyLevel.MODERATE, DifficultyScore.of(challengeScore),
                DifficultyConfidence.of(confidence), adjustments, "explanation");
    }

    @Test
    void snapshotStartsAtZero() {
        DifficultyMetrics metrics = new DifficultyMetrics();

        DifficultyMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalProfilesGenerated()).isZero();
        assertThat(snapshot.averageChallengeScore()).isZero();
        assertThat(snapshot.averageConfidence()).isZero();
        assertThat(snapshot.totalIncreaseAdjustments()).isZero();
        assertThat(snapshot.totalDecreaseAdjustments()).isZero();
        assertThat(snapshot.totalMaintainAdjustments()).isZero();
    }

    @Test
    void recordProfileGeneratedAccumulatesCountsAndAverages() {
        DifficultyMetrics metrics = new DifficultyMetrics();

        metrics.recordProfileGenerated(recommendation(0.6, 0.8, DifficultyAdjustment.Direction.INCREASE,
                DifficultyAdjustment.Direction.DECREASE, DifficultyAdjustment.Direction.MAINTAIN));
        metrics.recordProfileGenerated(recommendation(0.4, 0.6, DifficultyAdjustment.Direction.INCREASE));

        DifficultyMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalProfilesGenerated()).isEqualTo(2);
        assertThat(snapshot.averageChallengeScore()).isEqualTo(0.5);
        assertThat(snapshot.averageConfidence()).isEqualTo(0.7);
        assertThat(snapshot.totalIncreaseAdjustments()).isEqualTo(2);
        assertThat(snapshot.totalDecreaseAdjustments()).isEqualTo(1);
        assertThat(snapshot.totalMaintainAdjustments()).isEqualTo(1);
    }
}
