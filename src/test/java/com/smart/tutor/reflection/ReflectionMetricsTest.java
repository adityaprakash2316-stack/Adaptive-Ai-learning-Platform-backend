package com.smart.tutor.reflection;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ReflectionMetricsTest {

    private final ReflectionMetrics metrics = new ReflectionMetrics(new SimpleMeterRegistry());

    private ReflectionReport report(double scoreValue, double confidenceValue, int strengths, int weaknesses,
                                     int improvementOpportunities, int insights) {
        ReflectionScore score = ReflectionScore.of(scoreValue);
        ReflectionConfidence confidence = ReflectionConfidence.of(confidenceValue);
        ReflectionSummary summary = ReflectionSummary.of("Headline", List.of());
        List<ReflectionObservation> strengthList = strengths == 0 ? List.of()
                : List.of(ReflectionObservation.of(ReflectionObservation.Type.STRENGTH, "desc", "dimension"));
        List<ReflectionObservation> weaknessList = weaknesses == 0 ? List.of()
                : List.of(ReflectionObservation.of(ReflectionObservation.Type.WEAKNESS, "desc", "dimension"));
        List<ReflectionObservation> improvementList = improvementOpportunities == 0 ? List.of()
                : List.of(ReflectionObservation.of(ReflectionObservation.Type.IMPROVEMENT_OPPORTUNITY, "desc",
                        "dimension"));
        List<ReflectionInsight> insightList = insights == 0 ? List.of()
                : List.of(ReflectionInsight.of(ReflectionInsight.Type.DECISION_QUALITY_NOTE, "desc", "dimension"));
        return ReflectionReport.of("reflection-1-100", 1L, score, score, score, score, score, score, score,
                strengthList, weaknessList, improvementList, confidence, insightList, summary);
    }

    @Test
    void snapshotReturnsZeroedValuesBeforeAnyRecordCall() {
        ReflectionMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalReflectionsGenerated()).isZero();
        assertThat(snapshot.averageReflectionScore()).isZero();
    }

    @Test
    void recordReflectionGeneratedAccumulatesTotalsAndAveragesViaMicrometer() {
        metrics.recordReflectionGenerated(report(0.8, 0.8, 1, 0, 0, 1));
        metrics.recordReflectionGenerated(report(0.4, 0.4, 0, 1, 1, 1));

        ReflectionMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalReflectionsGenerated()).isEqualTo(2);
        assertThat(snapshot.averageReflectionScore()).isCloseTo(0.6, within(0.001));
        assertThat(snapshot.averageConfidence()).isCloseTo(0.6, within(0.001));
        assertThat(snapshot.totalStrengthsGenerated()).isEqualTo(1);
        assertThat(snapshot.totalWeaknessesGenerated()).isEqualTo(1);
        assertThat(snapshot.totalImprovementOpportunitiesGenerated()).isEqualTo(1);
        assertThat(snapshot.totalInsightsGenerated()).isEqualTo(2);
    }

    @Test
    void recordReflectionGeneratedRejectsNullReport() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> metrics.recordReflectionGenerated(null))
                .isInstanceOf(NullPointerException.class);
    }
}
