package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class LearningPathStatisticsTest {

    @Test
    void emptyReturnsZeroedStatistics() {
        LearningPathStatistics statistics = LearningPathStatistics.empty();

        assertThat(statistics.totalPathsGenerated()).isZero();
        assertThat(statistics.averageGoalCount()).isZero();
        assertThat(statistics.averageMilestoneCount()).isZero();
        assertThat(statistics.primaryGoalTypeDistribution()).isEmpty();
    }

    @Test
    void recordHoldsProvidedValues() {
        LearningPathStatistics statistics = new LearningPathStatistics(10, 3.5, 6.0,
                Map.of("SHORT_TERM", 4L, "LONG_TERM", 6L));

        assertThat(statistics.totalPathsGenerated()).isEqualTo(10);
        assertThat(statistics.averageGoalCount()).isEqualTo(3.5);
        assertThat(statistics.averageMilestoneCount()).isEqualTo(6.0);
        assertThat(statistics.primaryGoalTypeDistribution()).containsEntry("SHORT_TERM", 4L)
                .containsEntry("LONG_TERM", 6L);
    }
}
