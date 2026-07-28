package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.difficulty.DifficultyScore;
import com.smart.tutor.knowledgegap.KnowledgeGap;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LearningPathContextTest {

    private LearningPathContext build(List<String> gapWeak, List<String> gapMissing) {
        return new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0, 65.0, "STEADY",
                "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(), List.of(),
                KnowledgeGapScore.Band.MEDIUM, 50.0, gapWeak, gapMissing, DifficultyLevel.MODERATE, 55.0, List.of(),
                List.of(), 3.5, 4.0, 5, List.of());
    }

    @Test
    void constructorDefaultsNullListsToEmpty() {
        LearningPathContext context = build(null, null);

        assertThat(context.gapWeakConceptNames()).isEmpty();
        assertThat(context.gapMissingConceptNames()).isEmpty();
        assertThat(context.recommendedTopicNames()).isEmpty();
        assertThat(context.recommendedRevisionNames()).isEmpty();
        assertThat(context.strongConcepts()).isEmpty();
        assertThat(context.weakConcepts()).isEmpty();
        assertThat(context.recentAdaptationStates()).isEmpty();
    }

    @Test
    void constructorRejectsNullStudentId() {
        assertThatThrownBy(() -> new LearningPathContext(null, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0,
                65.0, "STEADY", "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(),
                List.of(), KnowledgeGapScore.Band.MEDIUM, 50.0, List.of(), List.of(), DifficultyLevel.MODERATE, 55.0,
                List.of(), List.of(), 3.5, 4.0, 5, List.of())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullBandsAndPriority() {
        assertThatThrownBy(() -> new LearningPathContext(1L, null, 60.0, 5.0, 70.0, 65.0, "STEADY", "MODERATE", 30,
                "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(), List.of(),
                KnowledgeGapScore.Band.MEDIUM, 50.0, List.of(), List.of(), DifficultyLevel.MODERATE, 55.0, List.of(),
                List.of(), 3.5, 4.0, 5, List.of())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0,
                65.0, "STEADY", "MODERATE", 30, "ACHIEVEMENT", null, List.of(), List.of(),
                KnowledgeGapScore.Band.MEDIUM, 50.0, List.of(), List.of(), DifficultyLevel.MODERATE, 55.0, List.of(),
                List.of(), 3.5, 4.0, 5, List.of())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0,
                65.0, "STEADY", "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(),
                List.of(), null, 50.0, List.of(), List.of(), DifficultyLevel.MODERATE, 55.0, List.of(), List.of(),
                3.5, 4.0, 5, List.of())).isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0,
                65.0, "STEADY", "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(),
                List.of(), KnowledgeGapScore.Band.MEDIUM, 50.0, List.of(), List.of(), null, 55.0, List.of(),
                List.of(), 3.5, 4.0, 5, List.of())).isInstanceOf(NullPointerException.class);
    }

    @Test
    void fromBuildsContextFromAllUpstreamReports() {
        LearningAnalyticsReport analyticsReport = mock(LearningAnalyticsReport.class);
        LearningStatistics statistics = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.6),
                LearningAnalyticsTrend.of("mastery", List.of(0.5, 0.6)), 5);
        when(analyticsReport.masteryStatistics()).thenReturn(statistics);
        when(analyticsReport.accuracyStatistics()).thenReturn(statistics);
        when(analyticsReport.engagementStatistics()).thenReturn(statistics);
        when(analyticsReport.learningVelocity()).thenReturn(LearningAnalyticsScore.of(0.6));

        PersonalizationProfile personalizationProfile = mock(PersonalizationProfile.class);
        when(personalizationProfile.preferredPace()).thenReturn("STEADY");
        when(personalizationProfile.preferredDifficulty()).thenReturn("MODERATE");
        when(personalizationProfile.preferredSessionDurationMinutes()).thenReturn(30);
        when(personalizationProfile.motivationPattern()).thenReturn("ACHIEVEMENT");

        RecommendationResult recommendationResult = mock(RecommendationResult.class);
        when(recommendationResult.priority()).thenReturn(RecommendationResult.Priority.HIGH);
        when(recommendationResult.recommendedTopics()).thenReturn(List.of());
        when(recommendationResult.recommendedRevision()).thenReturn(List.of());

        KnowledgeGap weakGap = KnowledgeGap.of(KnowledgeGap.Type.WEAK_CONCEPT, "Recursion", null,
                KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.6), "reason");
        KnowledgeGap missingGap = KnowledgeGap.of(KnowledgeGap.Type.PREREQUISITE_GAP, "Pointers", null,
                KnowledgeGapScore.of(0.7), KnowledgeGapConfidence.of(0.6), "reason");
        KnowledgeGapReport knowledgeGapReport = mock(KnowledgeGapReport.class);
        when(knowledgeGapReport.severity()).thenReturn(KnowledgeGapScore.of(0.6));
        when(knowledgeGapReport.weakConcepts()).thenReturn(List.of(weakGap));
        when(knowledgeGapReport.missingConcepts()).thenReturn(List.of(missingGap));

        DifficultyProfile difficultyProfile = mock(DifficultyProfile.class);
        when(difficultyProfile.recommendedDifficulty()).thenReturn(DifficultyLevel.CHALLENGING);
        when(difficultyProfile.challengeScore()).thenReturn(DifficultyScore.of(0.7));

        StudentLearningProfile profile = mock(StudentLearningProfile.class);
        when(profile.getStrongConcepts()).thenReturn(List.of("Loops"));
        when(profile.getWeakConcepts()).thenReturn(List.of("Recursion"));
        when(profile.getLearningVelocity()).thenReturn(3.5);
        when(profile.getStudyFrequency()).thenReturn(4.0);

        TutorHistory completedSession = mock(TutorHistory.class);
        when(completedSession.getFinalStatus()).thenReturn("COMPLETED");

        AdaptationHistory adaptation = mock(AdaptationHistory.class);
        when(adaptation.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(adaptation.getAdaptationState()).thenReturn("STABLE");

        LearningPathContext context = LearningPathContext.from(1L, analyticsReport, personalizationProfile,
                recommendationResult, knowledgeGapReport, difficultyProfile, profile, List.of(completedSession),
                List.of(adaptation));

        assertThat(context.studentId()).isEqualTo(1L);
        assertThat(context.analyticsMasteryValue()).isEqualTo(0.6);
        assertThat(context.recommendationPriority()).isEqualTo(RecommendationResult.Priority.HIGH);
        assertThat(context.gapSeverityValue()).isEqualTo(0.6);
        assertThat(context.gapWeakConceptNames()).containsExactly("Recursion");
        assertThat(context.gapMissingConceptNames()).containsExactly("Pointers");
        assertThat(context.difficultyRecommendedLevel()).isEqualTo(DifficultyLevel.CHALLENGING);
        assertThat(context.strongConcepts()).containsExactly("Loops");
        assertThat(context.completedTutorSessionCount()).isEqualTo(1);
        assertThat(context.recentAdaptationStates()).containsExactly("STABLE");
    }

    @Test
    void fromHandlesNullProfileAndHistoryLists() {
        LearningAnalyticsReport analyticsReport = mock(LearningAnalyticsReport.class);
        LearningStatistics statistics = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.6),
                LearningAnalyticsTrend.of("mastery", List.of(0.5, 0.6)), 5);
        when(analyticsReport.masteryStatistics()).thenReturn(statistics);
        when(analyticsReport.accuracyStatistics()).thenReturn(statistics);
        when(analyticsReport.engagementStatistics()).thenReturn(statistics);
        when(analyticsReport.learningVelocity()).thenReturn(LearningAnalyticsScore.of(0.6));

        PersonalizationProfile personalizationProfile = mock(PersonalizationProfile.class);
        when(personalizationProfile.preferredPace()).thenReturn("STEADY");
        when(personalizationProfile.preferredDifficulty()).thenReturn("MODERATE");
        when(personalizationProfile.motivationPattern()).thenReturn("ACHIEVEMENT");

        RecommendationResult recommendationResult = mock(RecommendationResult.class);
        when(recommendationResult.priority()).thenReturn(RecommendationResult.Priority.LOW);
        when(recommendationResult.recommendedTopics()).thenReturn(List.of());
        when(recommendationResult.recommendedRevision()).thenReturn(List.of());

        KnowledgeGapReport knowledgeGapReport = mock(KnowledgeGapReport.class);
        when(knowledgeGapReport.severity()).thenReturn(KnowledgeGapScore.of(0.2));
        when(knowledgeGapReport.weakConcepts()).thenReturn(List.of());
        when(knowledgeGapReport.missingConcepts()).thenReturn(List.of());

        DifficultyProfile difficultyProfile = mock(DifficultyProfile.class);
        when(difficultyProfile.recommendedDifficulty()).thenReturn(DifficultyLevel.EASY);
        when(difficultyProfile.challengeScore()).thenReturn(DifficultyScore.of(0.2));

        LearningPathContext context = LearningPathContext.from(1L, analyticsReport, personalizationProfile,
                recommendationResult, knowledgeGapReport, difficultyProfile, null, null, null);

        assertThat(context.strongConcepts()).isEmpty();
        assertThat(context.weakConcepts()).isEmpty();
        assertThat(context.profileLearningVelocity()).isNull();
        assertThat(context.profileStudyFrequency()).isNull();
        assertThat(context.completedTutorSessionCount()).isZero();
        assertThat(context.recentAdaptationStates()).isEmpty();
    }
}
