package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DifficultyContextTest {

    private DifficultyContext build(List<String> strongConcepts, List<String> weakConcepts) {
        return new DifficultyContext(1L, LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM,
                0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                KnowledgeGapScore.Band.MEDIUM, 0.3, 0, 0, 0, 0, RecommendationResult.Priority.MEDIUM, "MODERATE",
                "STEADY", 0.5, "BALANCED", strongConcepts, weakConcepts, null, null, null, null);
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        DifficultyContext context = build(null, null);

        assertThat(context.strongConcepts()).isEmpty();
        assertThat(context.weakConcepts()).isEmpty();
        assertThat(context.interactions()).isEmpty();
        assertThat(context.feedbackEntries()).isEmpty();
        assertThat(context.adaptations()).isEmpty();
        assertThat(context.tutorSessions()).isEmpty();
    }

    @Test
    void constructorRejectsNullStudentId() {
        assertThatThrownBy(() -> new DifficultyContext(null, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, KnowledgeGapScore.Band.MEDIUM, 0.3, 0, 0, 0, 0,
                RecommendationResult.Priority.MEDIUM, "MODERATE", "STEADY", 0.5, "BALANCED", List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullAnalyticsBand() {
        assertThatThrownBy(() -> new DifficultyContext(1L, null, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                KnowledgeGapScore.Band.MEDIUM, 0.3, 0, 0, 0, 0, RecommendationResult.Priority.MEDIUM, "MODERATE",
                "STEADY", 0.5, "BALANCED", List.of(), List.of(), List.of(), List.of(), List.of(), List.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullGapSeverityBand() {
        assertThatThrownBy(() -> new DifficultyContext(1L, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, null, 0.3, 0, 0, 0, 0, RecommendationResult.Priority.MEDIUM,
                "MODERATE", "STEADY", 0.5, "BALANCED", List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullRecommendationPriority() {
        assertThatThrownBy(() -> new DifficultyContext(1L, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, KnowledgeGapScore.Band.MEDIUM, 0.3, 0, 0, 0, 0, null,
                "MODERATE", "STEADY", 0.5, "BALANCED", List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullPersonalizationFields() {
        assertThatThrownBy(() -> new DifficultyContext(1L, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, LearningAnalyticsScore.Band.MEDIUM, 0.5,
                LearningAnalyticsScore.Band.MEDIUM, 0.5, KnowledgeGapScore.Band.MEDIUM, 0.3, 0, 0, 0, 0,
                RecommendationResult.Priority.MEDIUM, null, "STEADY", 0.5, "BALANCED", List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void interactionSnapshotHoldsProvidedFields() {
        DifficultyContext.InteractionSnapshot snapshot = new DifficultyContext.InteractionSnapshot("QUIZ",
                "CORRECT", 0.9, 0.8, 1, 1200L, LocalDateTime.now());

        assertThat(snapshot.lessonType()).isEqualTo("QUIZ");
        assertThat(snapshot.correctness()).isEqualTo("CORRECT");
        assertThat(snapshot.accuracyScore()).isEqualTo(0.9);
        assertThat(snapshot.confidenceScore()).isEqualTo(0.8);
        assertThat(snapshot.attemptNumber()).isEqualTo(1);
        assertThat(snapshot.responseTimeMillis()).isEqualTo(1200L);
    }

    @Test
    void fromBuildsContextFromAnalyticsPersonalizationRecommendationAndGapReports() {
        LearningAnalyticsReport analyticsReport = mock(LearningAnalyticsReport.class);
        LearningStatistics statistics = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.6),
                LearningAnalyticsTrend.of("mastery", List.of(0.5, 0.6)), 5);
        when(analyticsReport.masteryStatistics()).thenReturn(statistics);
        when(analyticsReport.accuracyStatistics()).thenReturn(statistics);
        when(analyticsReport.engagementStatistics()).thenReturn(statistics);
        when(analyticsReport.learningVelocity()).thenReturn(LearningAnalyticsScore.of(0.6));

        PersonalizationProfile personalizationProfile = mock(PersonalizationProfile.class);
        when(personalizationProfile.preferredDifficulty()).thenReturn("MODERATE");
        when(personalizationProfile.preferredPace()).thenReturn("STEADY");
        when(personalizationProfile.confidenceScore()).thenReturn(com.smart.tutor.personalization
                .PersonalizationConfidence.of(0.5));

        RecommendationResult recommendationResult = mock(RecommendationResult.class);
        when(recommendationResult.priority()).thenReturn(RecommendationResult.Priority.HIGH);

        KnowledgeGapReport knowledgeGapReport = mock(KnowledgeGapReport.class);
        when(knowledgeGapReport.severity()).thenReturn(KnowledgeGapScore.of(0.4));
        when(knowledgeGapReport.masteryGaps()).thenReturn(List.of());
        when(knowledgeGapReport.forgottenConcepts()).thenReturn(List.of());
        when(knowledgeGapReport.revisionNeeds()).thenReturn(List.of());
        when(knowledgeGapReport.prerequisiteGaps()).thenReturn(List.of());

        StudentLearningProfile profile = mock(StudentLearningProfile.class);
        when(profile.getLearningStyle()).thenReturn("DEEP_LEARNER");
        when(profile.getStrongConcepts()).thenReturn(List.of("Loops"));
        when(profile.getWeakConcepts()).thenReturn(List.of("Recursion"));

        InteractionHistory interaction = mock(InteractionHistory.class);
        when(interaction.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(interaction.getLessonType()).thenReturn("QUIZ");
        when(interaction.getCorrectness()).thenReturn("CORRECT");
        when(interaction.getAccuracyScore()).thenReturn(0.9);
        when(interaction.getConfidenceScore()).thenReturn(0.8);
        when(interaction.getAttemptNumber()).thenReturn(1);
        when(interaction.getResponseTimeMillis()).thenReturn(1000L);

        DifficultyContext context = DifficultyContext.from(1L, analyticsReport, personalizationProfile,
                recommendationResult, knowledgeGapReport, profile, List.of(), List.of(interaction), List.of(),
                List.of());

        assertThat(context.studentId()).isEqualTo(1L);
        assertThat(context.analyticsMasteryValue()).isEqualTo(0.6);
        assertThat(context.recommendationPriority()).isEqualTo(RecommendationResult.Priority.HIGH);
        assertThat(context.personalizationPreferredDifficulty()).isEqualTo("MODERATE");
        assertThat(context.profileLearningStyle()).isEqualTo("DEEP_LEARNER");
        assertThat(context.strongConcepts()).containsExactly("Loops");
        assertThat(context.interactions()).hasSize(1);
    }

    @Test
    void fromHandlesNullStudentLearningProfileAndHistoryLists() {
        LearningAnalyticsReport analyticsReport = mock(LearningAnalyticsReport.class);
        LearningStatistics statistics = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.6),
                LearningAnalyticsTrend.of("mastery", List.of(0.5, 0.6)), 5);
        when(analyticsReport.masteryStatistics()).thenReturn(statistics);
        when(analyticsReport.accuracyStatistics()).thenReturn(statistics);
        when(analyticsReport.engagementStatistics()).thenReturn(statistics);
        when(analyticsReport.learningVelocity()).thenReturn(LearningAnalyticsScore.of(0.6));

        PersonalizationProfile personalizationProfile = mock(PersonalizationProfile.class);
        when(personalizationProfile.preferredDifficulty()).thenReturn("MODERATE");
        when(personalizationProfile.preferredPace()).thenReturn("STEADY");
        when(personalizationProfile.confidenceScore()).thenReturn(com.smart.tutor.personalization
                .PersonalizationConfidence.of(0.5));

        RecommendationResult recommendationResult = mock(RecommendationResult.class);
        when(recommendationResult.priority()).thenReturn(RecommendationResult.Priority.LOW);

        KnowledgeGapReport knowledgeGapReport = mock(KnowledgeGapReport.class);
        when(knowledgeGapReport.severity()).thenReturn(KnowledgeGapScore.of(0.2));
        when(knowledgeGapReport.masteryGaps()).thenReturn(List.of());
        when(knowledgeGapReport.forgottenConcepts()).thenReturn(List.of());
        when(knowledgeGapReport.revisionNeeds()).thenReturn(List.of());
        when(knowledgeGapReport.prerequisiteGaps()).thenReturn(List.of());

        DifficultyContext context = DifficultyContext.from(1L, analyticsReport, personalizationProfile,
                recommendationResult, knowledgeGapReport, null, null, null, null, null);

        assertThat(context.profileLearningStyle()).isNull();
        assertThat(context.strongConcepts()).isEmpty();
        assertThat(context.weakConcepts()).isEmpty();
        assertThat(context.interactions()).isEmpty();
        assertThat(context.feedbackEntries()).isEmpty();
        assertThat(context.adaptations()).isEmpty();
        assertThat(context.tutorSessions()).isEmpty();
    }
}
