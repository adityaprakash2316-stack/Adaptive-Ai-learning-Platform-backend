package com.smart.tutor.personalization;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PersonalizationStatisticsTest {

    @Test
    void emptyReturnsAllZeroedFieldsAndEmptyDistributions() {
        PersonalizationStatistics statistics = PersonalizationStatistics.empty();

        assertThat(statistics.totalProfilesGenerated()).isZero();
        assertThat(statistics.averageConfidenceValue()).isZero();
        assertThat(statistics.learningStyleDistribution()).isEmpty();
        assertThat(statistics.preferredPaceDistribution()).isEmpty();
    }

    @Test
    void constructorRetainsSuppliedValues() {
        PersonalizationStatistics statistics = new PersonalizationStatistics(10, 0.65,
                Map.of("VISUAL", 6L, "TEXTUAL", 4L), Map.of("MODERATE", 7L, "FAST", 3L));

        assertThat(statistics.totalProfilesGenerated()).isEqualTo(10);
        assertThat(statistics.averageConfidenceValue()).isEqualTo(0.65);
        assertThat(statistics.learningStyleDistribution()).containsEntry("VISUAL", 6L).containsEntry("TEXTUAL", 4L);
        assertThat(statistics.preferredPaceDistribution()).containsEntry("MODERATE", 7L).containsEntry("FAST", 3L);
    }
}
