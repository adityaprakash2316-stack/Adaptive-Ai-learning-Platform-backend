package com.smart.tutor.recommendation;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationStatisticsTest {

    @Test
    void emptyReturnsAllZeroedFieldsAndEmptyDistribution() {
        RecommendationStatistics statistics = RecommendationStatistics.empty();

        assertThat(statistics.totalRecommendationsGenerated()).isZero();
        assertThat(statistics.averageScoreValue()).isZero();
        assertThat(statistics.averageConfidenceValue()).isZero();
        assertThat(statistics.priorityDistribution()).isEmpty();
    }

    @Test
    void constructorRetainsSuppliedValues() {
        RecommendationStatistics statistics = new RecommendationStatistics(10, 0.6, 0.65,
                Map.of("HIGH", 4L, "MEDIUM", 6L));

        assertThat(statistics.totalRecommendationsGenerated()).isEqualTo(10);
        assertThat(statistics.averageScoreValue()).isEqualTo(0.6);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.65);
        assertThat(statistics.priorityDistribution()).containsEntry("HIGH", 4L).containsEntry("MEDIUM", 6L);
    }
}
