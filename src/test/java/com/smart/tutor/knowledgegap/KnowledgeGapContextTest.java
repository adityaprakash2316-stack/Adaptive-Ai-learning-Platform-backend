package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KnowledgeGapContextTest {

    private KnowledgeGapContext build(List<String> recommendationWeakTopics, List<String> strongConcepts,
                                       List<String> weakConcepts) {
        return new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED", RecommendationResult.Priority.MEDIUM,
                recommendationWeakTopics, "VISUAL", strongConcepts, weakConcepts, null, null, null, null,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        KnowledgeGapContext context = build(null, null, null);

        assertThat(context.recommendationWeakTopics()).isEmpty();
        assertThat(context.strongConcepts()).isEmpty();
        assertThat(context.weakConcepts()).isEmpty();
        assertThat(context.interactions()).isEmpty();
        assertThat(context.feedbackEntries()).isEmpty();
        assertThat(context.adaptations()).isEmpty();
        assertThat(context.tutorSessions()).isEmpty();
    }

    @Test
    void constructorRejectsNullStudentId() {
        assertThatThrownBy(() -> new KnowledgeGapContext(null, "BALANCED", "WEEKLY", "QUIZ_BASED",
                RecommendationResult.Priority.MEDIUM, List.of(), "VISUAL", List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullPersonalizationFields() {
        assertThatThrownBy(() -> new KnowledgeGapContext(1L, null, "WEEKLY", "QUIZ_BASED",
                RecommendationResult.Priority.MEDIUM, List.of(), "VISUAL", List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullAnalyticsBands() {
        assertThatThrownBy(() -> new KnowledgeGapContext(1L, "BALANCED", "WEEKLY", "QUIZ_BASED",
                RecommendationResult.Priority.MEDIUM, List.of(), "VISUAL", List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), null, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void interactionSnapshotHoldsProvidedFields() {
        KnowledgeGapContext.InteractionSnapshot snapshot =
                new KnowledgeGapContext.InteractionSnapshot("QUIZ", "CORRECT", 0.9, 0.8, 1, null);

        assertThat(snapshot.lessonType()).isEqualTo("QUIZ");
        assertThat(snapshot.correctness()).isEqualTo("CORRECT");
        assertThat(snapshot.accuracyScore()).isEqualTo(0.9);
        assertThat(snapshot.attemptNumber()).isEqualTo(1);
    }
}
