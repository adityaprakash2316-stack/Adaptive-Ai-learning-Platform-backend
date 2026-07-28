package com.smart.tutor.adaptation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptationMetricsTest {

    @Test
    void snapshotStartsAtAllZeroes() {
        AdaptationMetrics metrics = new AdaptationMetrics();

        AdaptationMetrics.AdaptationMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalAdaptationsApplied()).isZero();
        assertThat(snapshot.totalStruggling()).isZero();
        assertThat(snapshot.totalDeveloping()).isZero();
        assertThat(snapshot.totalProgressing()).isZero();
        assertThat(snapshot.totalProficient()).isZero();
        assertThat(snapshot.totalExcelling()).isZero();
        assertThat(snapshot.totalConceptsReinforced()).isZero();
        assertThat(snapshot.totalConceptsFlagged()).isZero();
        assertThat(snapshot.averageSessionPerformance()).isEqualTo(0.0);
    }

    @Test
    void recordAdaptationAppliedIncrementsStateBucketAndSums() {
        AdaptationMetrics metrics = new AdaptationMetrics();

        metrics.recordAdaptationApplied(AdaptationState.PROFICIENT, 0.8, 2, 1);
        metrics.recordAdaptationApplied(AdaptationState.STRUGGLING, 0.2, 0, 3);

        AdaptationMetrics.AdaptationMetricsSnapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalAdaptationsApplied()).isEqualTo(2);
        assertThat(snapshot.totalProficient()).isEqualTo(1);
        assertThat(snapshot.totalStruggling()).isEqualTo(1);
        assertThat(snapshot.totalConceptsReinforced()).isEqualTo(2);
        assertThat(snapshot.totalConceptsFlagged()).isEqualTo(4);
        assertThat(snapshot.averageSessionPerformance()).isEqualTo(0.5);
    }
}
