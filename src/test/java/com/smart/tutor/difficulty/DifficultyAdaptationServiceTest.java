package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.difficulty.event.DifficultyEventPublisher;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.personalization.PersonalizationConfidence;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DifficultyAdaptationServiceTest {

    @Mock
    private DifficultyAdaptationEngine engine;

    @Mock
    private DifficultyFactory factory;

    @Mock
    private DifficultyHistoryService historyService;

    @Mock
    private DifficultyAuditService auditService;

    @Mock
    private DifficultyMetrics metrics;

    @Mock
    private DifficultyEventPublisher eventPublisher;

    @Mock
    private LearningAnalyticsService analyticsService;

    @Mock
    private PersonalizationService personalizationService;

    @Mock
    private RecommendationService recommendationService;

    @Mock
    private KnowledgeGapService knowledgeGapService;

    @Mock
    private StudentLearningProfileRepository profileRepository;

    @Mock
    private TutorHistoryRepository tutorHistoryRepository;

    @Mock
    private InteractionHistoryRepository interactionHistoryRepository;

    @Mock
    private FeedbackHistoryRepository feedbackHistoryRepository;

    @Mock
    private AdaptationHistoryRepository adaptationHistoryRepository;

    private DifficultyAdaptationService service;

    @BeforeEach
    void setUp() {
        service = new DifficultyAdaptationService(engine, factory, historyService, auditService, metrics,
                eventPublisher, analyticsService, personalizationService, recommendationService, knowledgeGapService,
                profileRepository, tutorHistoryRepository, interactionHistoryRepository, feedbackHistoryRepository,
                adaptationHistoryRepository);
    }

    private void stubContextBuild(Long studentId) {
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
        when(personalizationProfile.confidenceScore()).thenReturn(PersonalizationConfidence.of(0.5));

        RecommendationResult recommendationResult = mock(RecommendationResult.class);
        when(recommendationResult.priority()).thenReturn(RecommendationResult.Priority.MEDIUM);

        KnowledgeGapReport knowledgeGapReport = mock(KnowledgeGapReport.class);
        when(knowledgeGapReport.severity()).thenReturn(KnowledgeGapScore.of(0.4));
        when(knowledgeGapReport.masteryGaps()).thenReturn(List.of());
        when(knowledgeGapReport.forgottenConcepts()).thenReturn(List.of());
        when(knowledgeGapReport.revisionNeeds()).thenReturn(List.of());
        when(knowledgeGapReport.prerequisiteGaps()).thenReturn(List.of());

        when(analyticsService.preview(studentId)).thenReturn(analyticsReport);
        when(personalizationService.preview(studentId)).thenReturn(personalizationProfile);
        when(recommendationService.preview(studentId)).thenReturn(recommendationResult);
        when(knowledgeGapService.preview(studentId)).thenReturn(knowledgeGapReport);
        when(profileRepository.findByStudentId(studentId)).thenReturn(Optional.empty());
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
    }

    private DifficultyProfile profile() {
        DifficultySummary summary = DifficultySummary.of("headline", List.of("highlight-1"));
        return DifficultyProfile.of("difficulty-1-100", 1L, DifficultyLevel.MODERATE, DifficultyScore.of(0.5),
                DifficultyConfidence.of(0.6), "explanation", List.of("factor-1"), summary);
    }

    @Test
    void evaluateBuildsContextRunsEngineStoresAndPublishesEvents() {
        stubContextBuild(1L);
        DifficultyRecommendation recommendation = mock(DifficultyRecommendation.class);
        DifficultyResult result = new DifficultyResult(recommendation);
        when(engine.adapt(any(DifficultyContext.class))).thenReturn(result);
        when(factory.build(any(), any(), any())).thenReturn(profile());

        DifficultyProfile profile = service.evaluate(1L);

        assertThat(profile.difficultyId()).isEqualTo("difficulty-1-100");
        verify(historyService).record(profile);
        verify(auditService).record(eq("difficulty-1-100"), any(DifficultyContext.class), eq(recommendation));
        verify(metrics).recordProfileGenerated(recommendation);
        verify(eventPublisher).publishStarted(any());
        verify(eventPublisher).publishCalculated(any());
        verify(eventPublisher).publishStored(any());
        verify(eventPublisher).publishCompleted(any());
    }

    @Test
    void previewBuildsProfileWithoutStoringOrPublishing() {
        stubContextBuild(1L);
        DifficultyRecommendation recommendation = mock(DifficultyRecommendation.class);
        DifficultyResult result = new DifficultyResult(recommendation);
        when(engine.adapt(any(DifficultyContext.class))).thenReturn(result);
        when(factory.build(any(), any(), any())).thenReturn(profile());

        DifficultyProfile profile = service.preview(1L);

        assertThat(profile.difficultyId()).isEqualTo("difficulty-1-100");
        verify(historyService, never()).record(any());
        verify(auditService, never()).record(any(), any(), any());
        verify(eventPublisher, never()).publishStarted(any());
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(1L)).thenReturn(List.of());

        List<DifficultyHistory> history = service.historyForStudent(1L);

        assertThat(history).isEmpty();
        verify(historyService).forStudent(1L);
    }

    @Test
    void evaluateRejectsNullStudentId() {
        assertThatThrownBy(() -> service.evaluate(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void previewRejectsNullStudentId() {
        assertThatThrownBy(() -> service.preview(null)).isInstanceOf(NullPointerException.class);
    }
}
