package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapFactoryTest {

    private final KnowledgeGapFactory factory = new KnowledgeGapFactory();

    private KnowledgeGapContext context() {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                List.of("Recursion"), "VISUAL", List.of("Arrays"), List.of("Recursion"), List.of(), List.of(),
                List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    private KnowledgeGapResult result() {
        KnowledgeGap weakGap = KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, "Recursion", null,
                KnowledgeGapScore.of(0.7), KnowledgeGapConfidence.of(0.7), "reason");
        KnowledgeGap prereqGap = KnowledgeGap.of(KnowledgeGap.Type.PREREQUISITE_GAP, "Loops", 2L,
                KnowledgeGapScore.of(0.6), KnowledgeGapConfidence.of(0.6), "reason");
        KnowledgeGapProfile profile = new KnowledgeGapProfile(List.of(), List.of(weakGap), List.of(prereqGap),
                List.of(), List.of(), List.of(), List.of(), KnowledgeGapScore.of(0.65),
                KnowledgeGapConfidence.of(0.65), List.of());
        return new KnowledgeGapResult(profile);
    }

    @Test
    void buildPopulatesGapIdAndStudentId() {
        KnowledgeGapReport report = factory.build(7L, context(), result());

        assertThat(report.gapId()).startsWith("gap-7-");
        assertThat(report.studentId()).isEqualTo(7L);
    }

    @Test
    void buildCopiesProfileListsIntoReport() {
        KnowledgeGapReport report = factory.build(1L, context(), result());

        assertThat(report.weakConcepts()).hasSize(1);
        assertThat(report.prerequisiteGaps()).hasSize(1);
    }

    @Test
    void buildDerivesRecommendedRevisionAreasFromGapConceptNames() {
        KnowledgeGapReport report = factory.build(1L, context(), result());

        assertThat(report.recommendedRevisionAreas()).contains("Recursion", "Loops");
    }

    @Test
    void buildRejectsNullArguments() {
        assertThatThrownBy(() -> factory.build(null, context(), result())).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, null, result())).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, context(), null)).isInstanceOf(NullPointerException.class);
    }
}
