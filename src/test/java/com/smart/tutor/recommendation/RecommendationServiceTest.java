package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsSummary;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.model.RecommendationHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.personalization.PersonalizationConfidence;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.personalization.PersonalizationSummary;
import com.smart.tutor.recommendation.event.RecommendationCompletedEvent;
import com.smart.tutor.recommendation.event.RecommendationEventPublisher;
import com.smart.tutor.recommendation.event.RecommendationGeneratedEvent;
import com.smart.tutor.recommendation.event.RecommendationStartedEvent;
import com.smart.tutor.recommendation.event.RecommendationStoredEvent;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock private RecommendationEngine engine;
    @Mock private RecommendationFactory factory;
    @Mock private RecommendationHistoryService historyService;
    @Mock private RecommendationAuditService auditService;
    @Mock private RecommendationMetrics metrics;
    @Mock private RecommendationEventPublisher eventPublisher;
    @Mock private LearningAnalyticsService analyticsService;
    @Mock private PersonalizationService personalizationService;
    @Mock private StudentLearningProfileRepository profileRepository;
    @Mock private TutorHistoryRepository tutorHistoryRepository;
    @Mock private InteractionHistoryRepository interactionHistoryRepository;
    @Mock private FeedbackHistoryRepository feedbackHistoryRepository;
    @Mock private AdaptationHistoryRepository adaptationHistoryRepository;

    private RecommendationService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationService(engine, factory, historyService, auditService, metrics, eventPublisher,
                analyticsService, personalizationService, profileRepository, tutorHistoryRepository,
                interactionHistoryRepository, feedbackHistoryRepository, adaptationHistoryRepository);
    }

    private void stubEmptyHistoryFor(Long studentId) {
        when(analyticsService.preview(studentId)).thenReturn(analyticsReport());
        when(personalizationService.preview(studentId)).thenReturn(personalizationProfile());
        when(profileRepository.findByStudentId(studentId)).thenReturn(Optional.empty());
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
    }

    private LearningAnalyticsReport analyticsReport() {
        LearningStatistics stats = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.5),
                LearningAnalyticsTrend.of("mastery", List.of()), 1);
        return LearningAnalyticsReport.of("analytics-1", 1L, LearningAnalyticsSummary.of("Headline", List.of()),
                stats, stats, stats, LearningAnalyticsScore.of(0.5), List.of(), List.of(), Map.of());
    }

    private PersonalizationProfile personalizationProfile() {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(0.5);
        PersonalizationSummary summary = PersonalizationSummary.of("Headline", List.of());
        return PersonalizationProfile.of("personalization-1-100", 1L, "VISUAL", "MODERATE", 20, "BALANCED",
                "DETAILED", "VISUAL", "WEEKLY", "QUIZ_BASED", "PRACTICE_DRIVEN", "GOAL_ORIENTED", confidence,
                List.of(), List.of(), summary);
    }

    private RecommendationProfile profile() {
        RecommendationScore score = RecommendationScore.of(0.5);
        RecommendationConfidence confidence = RecommendationConfidence.of(0.5);
        return new RecommendationProfile(
                new TopicRecommendationGenerator.Result(List.of(), confidence),
                new PracticeRecommendationGenerator.Result(List.of(), confidence),
                new RevisionRecommendationGenerator.Result(List.of(), confidence),
                new ResourceRecommendationGenerator.Result(List.of(), confidence),
                score, confidence, List.of());
    }

    private RecommendationResult result() {
        RecommendationScore score = RecommendationScore.of(0.5);
        RecommendationConfidence confidence = RecommendationConfidence.of(0.5);
        RecommendationSummary summary = RecommendationSummary.of("Headline", List.of());
        return RecommendationResult.of("recommendation-1-100", 1L, List.of(), List.of(), List.of(), List.of(),
                RecommendationResult.Priority.MEDIUM, score, confidence, List.of(), summary);
    }

    @Test
    void generateBuildsContextRunsEngineAndPersistsHistoryAndAudit() {
        stubEmptyHistoryFor(1L);
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile());
        when(engine.generate(any(RecommendationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(result());

        RecommendationResult actual = service.generate(1L);

        assertThat(actual.recommendationId()).isEqualTo("recommendation-1-100");
        verify(historyService).record(actual);
        verify(auditService).record(eq("recommendation-1-100"), any(RecommendationContext.class), eq(outcome.profile()));
        verify(metrics).recordRecommendationGenerated(outcome.profile());
    }

    @Test
    void generatePublishesAllFourLifecycleEventsInOrder() {
        stubEmptyHistoryFor(1L);
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile());
        when(engine.generate(any(RecommendationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(result());

        service.generate(1L);

        InOrder order = inOrder(eventPublisher);
        order.verify(eventPublisher).publishStarted(any(RecommendationStartedEvent.class));
        order.verify(eventPublisher).publishGenerated(any(RecommendationGeneratedEvent.class));
        order.verify(eventPublisher).publishStored(any(RecommendationStoredEvent.class));
        order.verify(eventPublisher).publishCompleted(any(RecommendationCompletedEvent.class));
    }

    @Test
    void previewBuildsResultWithoutPersistingOrPublishingEvents() {
        stubEmptyHistoryFor(1L);
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile());
        when(engine.generate(any(RecommendationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(result());

        RecommendationResult actual = service.preview(1L);

        assertThat(actual.recommendationId()).isEqualTo("recommendation-1-100");
        verify(historyService, never()).record(any());
        verify(auditService, never()).record(any(), any(), any());
        verify(metrics, never()).recordRecommendationGenerated(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(1L)).thenReturn(List.of(new RecommendationHistory()));

        List<RecommendationHistory> historyList = service.historyForStudent(1L);

        assertThat(historyList).hasSize(1);
        verify(historyService).forStudent(1L);
    }

    @Test
    void generateBuildsContextFromAnalyticsPersonalizationProfileAndAllFourHistoryRepositories() {
        StudentLearningProfile profile = new StudentLearningProfile();
        when(analyticsService.preview(1L)).thenReturn(analyticsReport());
        when(personalizationService.preview(1L)).thenReturn(personalizationProfile());
        when(profileRepository.findByStudentId(1L)).thenReturn(Optional.of(profile));
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        RecommendationEngine.Outcome outcome = new RecommendationEngine.Outcome(profile());
        when(engine.generate(any(RecommendationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(result());

        service.preview(1L);

        verify(analyticsService).preview(1L);
        verify(personalizationService).preview(1L);
        verify(profileRepository).findByStudentId(1L);
        verify(tutorHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(interactionHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(feedbackHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(adaptationHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
    }
}
