package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapStatisticsTest {

    @Test
    void emptyReturnsZeroedStatistics() {
        KnowledgeGapStatistics statistics = KnowledgeGapStatistics.empty();

        assertThat(statistics.totalReportsGenerated()).isZero();
        assertThat(statistics.averageSeverityValue()).isZero();
        assertThat(statistics.averageConfidenceValue()).isZero();
        assertThat(statistics.severityDistribution()).isEmpty();
    }

    @Test
    void recordHoldsProvidedValues() {
        KnowledgeGapStatistics statistics = new KnowledgeGapStatistics(10, 0.55, 0.65,
                Map.of("MEDIUM", 6L, "HIGH", 4L));

        assertThat(statistics.totalReportsGenerated()).isEqualTo(10);
        assertThat(statistics.averageSeverityValue()).isEqualTo(0.55);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.65);
        assertThat(statistics.severityDistribution()).containsEntry("MEDIUM", 6L).containsEntry("HIGH", 4L);
    }
}
