package com.smart.tutor.knowledgegap;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapReportTest {

    private KnowledgeGapSummary summary() {
        return KnowledgeGapSummary.of("headline", List.of("highlight"));
    }

    @Test
    void ofGeneratesReportWithCurrentTimestamp() {
        KnowledgeGapReport report = KnowledgeGapReport.of("gap-1", 1L, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5),
                List.of(), summary());

        assertThat(report.gapId()).isEqualTo("gap-1");
        assertThat(report.studentId()).isEqualTo(1L);
        assertThat(report.timestamp()).isNotNull();
        assertThat(report.summary()).isEqualTo(summary());
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        KnowledgeGapReport report = KnowledgeGapReport.of("gap-1", 1L, null, null, null, null, null, null, null,
                KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5), null, summary());

        assertThat(report.missingConcepts()).isEmpty();
        assertThat(report.weakConcepts()).isEmpty();
        assertThat(report.prerequisiteGaps()).isEmpty();
        assertThat(report.masteryGaps()).isEmpty();
        assertThat(report.forgottenConcepts()).isEmpty();
        assertThat(report.revisionNeeds()).isEmpty();
        assertThat(report.dependencyAnalysis()).isEmpty();
        assertThat(report.recommendedRevisionAreas()).isEmpty();
    }

    @Test
    void constructorRejectsNullGapId() {
        assertThatThrownBy(() -> KnowledgeGapReport.of(null, 1L, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5),
                List.of(), summary())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullSummary() {
        assertThatThrownBy(() -> KnowledgeGapReport.of("gap-1", 1L, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5),
                List.of(), null)).isInstanceOf(NullPointerException.class);
    }
}
