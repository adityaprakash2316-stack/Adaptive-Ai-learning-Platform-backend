package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.knowledgegap.event.KnowledgeGapEventPublisher;
import com.smart.tutor.model.StudentLearningProfile;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeGapServiceTest {

    @Mock
    private KnowledgeGapEngine engine;

    @Mock
    private KnowledgeGapFactory factory;

    @Mock
    private KnowledgeGapHistoryService historyService;

    @Mock
    private KnowledgeGapAuditService auditService;

    @Mock
    private KnowledgeGapMetrics metrics;

    @Mock
    private KnowledgeGapEventPublisher eventPublisher;

    @Mock
    private LearningAnalyticsService analyticsService;

    @Mock
    private PersonalizationService personalizationService;

    @Mock
    private RecommendationService recommendationService;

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

    private KnowledgeGapService service;

    @BeforeEach
    void setUp() {
        service = new KnowledgeGapService(engine, factory, historyService, auditService, metrics, eventPublisher,
                analyticsService, personalizationService, recommendationService, profileRepository,
                tutorHistoryRepository, interactionHistoryRepository, feedbackHistoryRepository,
                adaptationHistoryRepository);
    }

    private void stubContextBuild(Long studentId) {
        LearningAnalyticsReport analyticsReport = mock(LearningAnalyticsReport.class);
        LearningStatistics statistics = LearningStatistics.of("mastery",
                LearningAnalyticsScore.of(0.6), com.smart.tutor.analytics.LearningAnalyticsTrend.of("mastery",
                        List.of(0.5, 0.6)), 5);
        when(analyticsReport.masteryStatistics()).thenReturn(statistics);
        when(analyticsReport.accuracyStatistics()).thenReturn(statistics);
        when(analyticsReport.engagementStatistics()).thenReturn(statistics);
        when(analyticsReport.learningVelocity()).thenReturn(LearningAnalyticsScore.of(0.6));
        when(analyticsReport.insights()).thenReturn(List.of());

        PersonalizationProfile personalizationProfile = mock(PersonalizationProfile.class);
        when(personalizationProfile.preferredDifficulty()).thenReturn("BALANCED");
        when(personalizationProfile.preferredRevisionFrequency()).thenReturn("WEEKLY");
        when(personalizationProfile.preferredAssessmentStyle()).thenReturn("QUIZ_BASED");

        RecommendationResult recommendationResult = mock(RecommendationResult.class);
        when(recommendationResult.priority()).thenReturn(RecommendationResult.Priority.MEDIUM);
        when(recommendationResult.recommendedTopics()).thenReturn(List.of());

        when(analyticsService.preview(studentId)).thenReturn(analyticsReport);
        when(personalizationService.preview(studentId)).thenReturn(personalizationProfile);
        when(recommendationService.preview(studentId)).thenReturn(recommendationResult);
        when(profileRepository.findByStudentId(studentId)).thenReturn(Optional.empty());
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
    }

    private KnowledgeGapReport report() {
        return KnowledgeGapReport.of("gap-1", 1L, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.5), List.of(),
                KnowledgeGapSummary.of("headline", List.of()));
    }

    @Test
    void detectBuildsContextRunsEngineStoresAndPublishesEvents() {
        stubContextBuild(1L);
        KnowledgeGapResult result = mock(KnowledgeGapResult.class);
        KnowledgeGapProfile profile = mock(KnowledgeGapProfile.class);
        when(result.profile()).thenReturn(profile);
        when(engine.detect(any(KnowledgeGapContext.class))).thenReturn(result);
        when(factory.build(any(), any(), any())).thenReturn(report());

        KnowledgeGapReport report = service.detect(1L);

        assertThat(report.gapId()).isEqualTo("gap-1");
        verify(historyService).record(report);
        verify(auditService).record(eq("gap-1"), any(KnowledgeGapContext.class), eq(profile));
        verify(metrics).recordReportGenerated(profile);
        verify(eventPublisher).publishStarted(any());
        verify(eventPublisher).publishDetected(any());
        verify(eventPublisher).publishStored(any());
        verify(eventPublisher).publishCompleted(any());
    }

    @Test
    void previewBuildsReportWithoutStoringOrPublishing() {
        stubContextBuild(1L);
        KnowledgeGapResult result = mock(KnowledgeGapResult.class);
        when(engine.detect(any(KnowledgeGapContext.class))).thenReturn(result);
        when(factory.build(any(), any(), any())).thenReturn(report());

        KnowledgeGapReport report = service.preview(1L);

        assertThat(report.gapId()).isEqualTo("gap-1");
        verify(historyService, org.mockito.Mockito.never()).record(any());
        verify(eventPublisher, org.mockito.Mockito.never()).publishStarted(any());
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(1L)).thenReturn(List.of());

        List<KnowledgeGapHistory> history = service.historyForStudent(1L);

        assertThat(history).isEmpty();
        verify(historyService).forStudent(1L);
    }

    @Test
    void detectRejectsNullStudentId() {
        assertThatThrownBy(() -> service.detect(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void previewRejectsNullStudentId() {
        assertThatThrownBy(() -> service.preview(null)).isInstanceOf(NullPointerException.class);
    }
}
