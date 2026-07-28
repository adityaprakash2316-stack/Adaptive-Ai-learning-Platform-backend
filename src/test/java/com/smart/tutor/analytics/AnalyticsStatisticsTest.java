package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsStatisticsTest {

    @Test
    void emptyReturnsZeroedStatistics() {
        AnalyticsStatistics statistics = AnalyticsStatistics.empty();

        assertThat(statistics.totalReportsGenerated()).isZero();
        assertThat(statistics.averageMasteryScore()).isZero();
        assertThat(statistics.averageEngagementScore()).isZero();
        assertThat(statistics.averageAccuracyScore()).isZero();
        assertThat(statistics.averageLearningVelocity()).isZero();
        assertThat(statistics.masteryBandDistribution()).isEmpty();
    }

    @Test
    void constructsWithProvidedValues() {
        Map<String, Long> distribution = Map.of("HIGH", 5L, "MEDIUM", 3L);

        AnalyticsStatistics statistics = new AnalyticsStatistics(8, 0.7, 0.6, 0.65, 0.5, distribution);

        assertThat(statistics.totalReportsGenerated()).isEqualTo(8);
        assertThat(statistics.masteryBandDistribution()).isEqualTo(distribution);
    }
}
