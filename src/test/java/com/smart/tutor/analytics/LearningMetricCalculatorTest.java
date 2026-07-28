package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class LearningMetricCalculatorTest {

    private final LearningMetricCalculator calculator = new LearningMetricCalculator();

    @Test
    void averageOfNullOrEmptyIsZero() {
        assertThat(calculator.average(null)).isZero();
        assertThat(calculator.average(List.of())).isZero();
    }

    @Test
    void averageComputesMean() {
        assertThat(calculator.average(List.of(1.0, 2.0, 3.0))).isEqualTo(2.0);
    }

    @Test
    void stabilityOfNullOrFewerThanTwoValuesIsOne() {
        assertThat(calculator.stability(null)).isEqualTo(1.0);
        assertThat(calculator.stability(List.of(1.0))).isEqualTo(1.0);
    }

    @Test
    void stabilityOfIdenticalValuesIsOne() {
        assertThat(calculator.stability(List.of(0.5, 0.5, 0.5))).isEqualTo(1.0);
    }

    @Test
    void stabilityDecreasesWithVariance() {
        double stability = calculator.stability(List.of(0.0, 1.0));
        assertThat(stability).isCloseTo(0.5, within(0.01));
    }

    @Test
    void completionRateOfNullOrEmptyIsZero() {
        assertThat(calculator.completionRate(null)).isZero();
        assertThat(calculator.completionRate(List.of())).isZero();
    }

    @Test
    void completionRateCountsOnlyFullCompletions() {
        double rate = calculator.completionRate(List.of(100.0, 50.0, 100.0));
        assertThat(rate).isCloseTo(2.0 / 3.0, within(0.0001));
    }

    @Test
    void sessionConsistencyOfNullOrFewerThanTwoTimestampsIsOne() {
        assertThat(calculator.sessionConsistency(null)).isEqualTo(1.0);
        assertThat(calculator.sessionConsistency(List.of(LocalDateTime.now()))).isEqualTo(1.0);
    }

    @Test
    void sessionConsistencyReflectsGapVariance() {
        LocalDateTime base = LocalDateTime.of(2026, 1, 1, 0, 0);
        List<LocalDateTime> timestamps = List.of(base, base.plusHours(10), base.plusHours(30));

        double consistency = calculator.sessionConsistency(timestamps);

        assertThat(consistency).isBetween(0.0, 1.0);
        assertThat(consistency).isLessThan(1.0);
    }

    @Test
    void revisionFrequencyIsZeroWhenEitherListIsEmpty() {
        assertThat(calculator.revisionFrequency(null, List.of("A"))).isZero();
        assertThat(calculator.revisionFrequency(List.of(), List.of("A"))).isZero();
        assertThat(calculator.revisionFrequency(List.of("A"), null)).isZero();
        assertThat(calculator.revisionFrequency(List.of("A"), List.of())).isZero();
    }

    @Test
    void revisionFrequencyComputesOverlapRatio() {
        double frequency = calculator.revisionFrequency(List.of("A", "B"), List.of("A"));
        assertThat(frequency).isEqualTo(0.5);
    }

    @Test
    void trendDelegatesToLearningAnalyticsTrend() {
        LearningAnalyticsTrend trend = calculator.trend("myMetric", List.of(1.0, 2.0));
        assertThat(trend.metricName()).isEqualTo("myMetric");
        assertThat(trend).isEqualTo(LearningAnalyticsTrend.of("myMetric", List.of(1.0, 2.0)));
    }
}
