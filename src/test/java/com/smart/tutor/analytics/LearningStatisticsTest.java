package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningStatisticsTest {

    @Test
    void ofDerivesValueBandAndDirectionFromScoreAndTrend() {
        LearningAnalyticsScore score = LearningAnalyticsScore.of(0.8);
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("mastery", List.of(0.2, 0.9));

        LearningStatistics statistics = LearningStatistics.of("mastery", score, trend, 12);

        assertThat(statistics.metricName()).isEqualTo("mastery");
        assertThat(statistics.value()).isEqualTo(0.8);
        assertThat(statistics.band()).isEqualTo(LearningAnalyticsScore.Band.HIGH);
        assertThat(statistics.trendDirection()).isEqualTo(LearningAnalyticsTrend.Direction.IMPROVING);
        assertThat(statistics.sampleSize()).isEqualTo(12);
    }

    @Test
    void canonicalConstructorClampsValue() {
        LearningStatistics statistics = new LearningStatistics("mastery", 1.5, LearningAnalyticsScore.Band.HIGH,
                LearningAnalyticsTrend.Direction.STABLE, 5);

        assertThat(statistics.value()).isEqualTo(1.0);
    }

    @Test
    void rejectsNegativeSampleSize() {
        assertThatThrownBy(() -> new LearningStatistics("mastery", 0.5, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsTrend.Direction.STABLE, -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sampleSize");
    }

    @Test
    void rejectsNullRequiredFields() {
        assertThatThrownBy(() -> new LearningStatistics(null, 0.5, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsTrend.Direction.STABLE, 1))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("metricName");
        assertThatThrownBy(() -> new LearningStatistics("mastery", 0.5, null,
                LearningAnalyticsTrend.Direction.STABLE, 1))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("band");
        assertThatThrownBy(() -> new LearningStatistics("mastery", 0.5, LearningAnalyticsScore.Band.MEDIUM,
                null, 1))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("trendDirection");
    }
}
