package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGapMetricsTest {

    private KnowledgeGapProfile profile(double severity, double confidence, int missing, int weak, int prereq,
                                         int mastery, int forgotten, int revision) {
        return new KnowledgeGapProfile(
                nCopiesGap(missing), nCopiesGap(weak), nCopiesGap(prereq), nCopiesGap(mastery),
                nCopiesGap(forgotten), nCopiesGap(revision), List.of(),
                KnowledgeGapScore.of(severity), KnowledgeGapConfidence.of(confidence), List.of());
    }

    private List<KnowledgeGap> nCopiesGap(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, "Concept" + i, null,
                        KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5), "reason"))
                .toList();
    }

    @Test
    void snapshotStartsAtZero() {
        KnowledgeGapMetrics metrics = new KnowledgeGapMetrics();

        KnowledgeGapMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalReportsGenerated()).isZero();
        assertThat(snapshot.averageSeverity()).isZero();
        assertThat(snapshot.averageConfidence()).isZero();
    }

    @Test
    void recordReportGeneratedAccumulatesCountsAndAverages() {
        KnowledgeGapMetrics metrics = new KnowledgeGapMetrics();

        metrics.recordReportGenerated(profile(0.6, 0.8, 1, 2, 3, 1, 1, 1));
        metrics.recordReportGenerated(profile(0.4, 0.6, 1, 0, 0, 0, 0, 0));

        KnowledgeGapMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalReportsGenerated()).isEqualTo(2);
        assertThat(snapshot.averageSeverity()).isEqualTo(0.5);
        assertThat(snapshot.averageConfidence()).isEqualTo(0.7);
        assertThat(snapshot.totalMissingConceptsDetected()).isEqualTo(2);
        assertThat(snapshot.totalWeakConceptsDetected()).isEqualTo(2);
        assertThat(snapshot.totalPrerequisiteGapsDetected()).isEqualTo(3);
        assertThat(snapshot.totalMasteryGapsDetected()).isEqualTo(1);
        assertThat(snapshot.totalForgottenConceptsDetected()).isEqualTo(1);
        assertThat(snapshot.totalRevisionNeedsDetected()).isEqualTo(1);
    }
}
