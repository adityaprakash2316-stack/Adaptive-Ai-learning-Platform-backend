package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class LearningAnalyticsTrendTest {

    @Test
    void fewerThanTwoValuesYieldsStableTrend() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("mastery", List.of(0.5));

        assertThat(trend.direction()).isEqualTo(LearningAnalyticsTrend.Direction.STABLE);
        assertThat(trend.changeMagnitude()).isZero();
    }

    @Test
    void secondHalfHigherThanFirstHalfYieldsImproving() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("mastery", List.of(0.2, 0.3, 0.8, 0.9));

        assertThat(trend.direction()).isEqualTo(LearningAnalyticsTrend.Direction.IMPROVING);
        assertThat(trend.changeMagnitude()).isCloseTo(0.6, within(0.0001));
    }

    @Test
    void secondHalfLowerThanFirstHalfYieldsDeclining() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("mastery", List.of(0.9, 0.8, 0.3, 0.2));

        assertThat(trend.direction()).isEqualTo(LearningAnalyticsTrend.Direction.DECLINING);
        assertThat(trend.changeMagnitude()).isCloseTo(-0.6, within(0.0001));
    }

    @Test
    void smallChangeWithinThresholdYieldsStable() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("mastery", List.of(0.5, 0.52));

        assertThat(trend.direction()).isEqualTo(LearningAnalyticsTrend.Direction.STABLE);
    }

    @Test
    void nullChronologicalValuesDefaultsToEmptyList() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("mastery", null);

        assertThat(trend.dataPoints()).isEmpty();
        assertThat(trend.direction()).isEqualTo(LearningAnalyticsTrend.Direction.STABLE);
    }

    @Test
    void dataPointsAreDefensivelyCopied() {
        List<Double> mutable = new ArrayList<>(List.of(0.1, 0.9));
        LearningAnalyticsTrend trend = new LearningAnalyticsTrend("mastery", LearningAnalyticsTrend.Direction.STABLE,
                0.0, mutable);
        mutable.add(0.5);

        assertThat(trend.dataPoints()).containsExactly(0.1, 0.9);
    }

    @Test
    void rejectsNullMetricNameAndDirection() {
        assertThatThrownBy(() -> LearningAnalyticsTrend.of(null, List.of()))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("metricName");
        assertThatThrownBy(() -> new LearningAnalyticsTrend("mastery", null, 0.0, List.of()))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("direction");
    }
}
