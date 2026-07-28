package com.smart.tutor.analytics;

import com.smart.tutor.analytics.event.AnalyticsCompletedEvent;
import com.smart.tutor.analytics.event.AnalyticsEventPublisher;
import com.smart.tutor.analytics.event.AnalyticsGeneratedEvent;
import com.smart.tutor.analytics.event.AnalyticsStartedEvent;
import com.smart.tutor.analytics.event.AnalyticsStoredEvent;
import com.smart.tutor.model.AnalyticsHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
import com.smart.tutor.repository.LearningDiagnosisHistoryRepository;
import com.smart.tutor.repository.StudentBehaviorRepository;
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
class LearningAnalyticsServiceTest {

    @Mock private LearningAnalyticsEngine engine;
    @Mock private AnalyticsFactory factory;
    @Mock private AnalyticsHistoryService historyService;
    @Mock private AnalyticsAuditService auditService;
    @Mock private LearningMetrics metrics;
    @Mock private AnalyticsEventPublisher eventPublisher;
    @Mock private StudentLearningProfileRepository profileRepository;
    @Mock private TutorHistoryRepository tutorHistoryRepository;
    @Mock private InteractionHistoryRepository interactionHistoryRepository;
    @Mock private FeedbackHistoryRepository feedbackHistoryRepository;
    @Mock private AdaptationHistoryRepository adaptationHistoryRepository;
    @Mock private LearningDiagnosisHistoryRepository diagnosisHistoryRepository;
    @Mock private StudentBehaviorRepository behaviorRepository;

    private LearningAnalyticsService service;

    @BeforeEach
    void setUp() {
        service = new LearningAnalyticsService(engine, factory, historyService, auditService, metrics,
                eventPublisher, profileRepository, tutorHistoryRepository, interactionHistoryRepository,
                feedbackHistoryRepository, adaptationHistoryRepository, diagnosisHistoryRepository,
                behaviorRepository);
    }

    private void stubEmptyHistoryFor(Long studentId) {
        when(profileRepository.findByStudentId(studentId)).thenReturn(Optional.empty());
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(diagnosisHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId)).thenReturn(List.of());
    }

    private LearningAnalyticsResult result() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("metric", List.of());
        LearningAnalyticsScore score = LearningAnalyticsScore.of(0.5);
        return new LearningAnalyticsResult(
                new LearningVelocityAnalyzer.Result(score, trend, 1.0),
                new MasteryProgressAnalyzer.Result(score, trend, Map.of()),
                new EngagementAnalyzer.Result(score, trend, 1.0),
                new AccuracyAnalyzer.Result(score, trend, 1.0),
                new ConfidenceAnalyzer.Result(score, trend, 1.0),
                new RetentionAnalyzer.Result(score, trend, 0.0),
                Map.of(), List.of());
    }

    private LearningAnalyticsReport report() {
        LearningStatistics stats = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.5),
                LearningAnalyticsTrend.of("mastery", List.of()), 1);
        return LearningAnalyticsReport.of("analytics-1", 1L, LearningAnalyticsSummary.of("Headline", List.of()),
                stats, stats, stats, LearningAnalyticsScore.of(0.5), List.of(), List.of(), Map.of());
    }

    @Test
    void generateBuildsContextRunsEngineAndPersistsHistoryAndAudit() {
        stubEmptyHistoryFor(1L);
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());
        when(engine.generate(any(LearningAnalyticsContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(report());

        LearningAnalyticsReport actual = service.generate(1L);

        assertThat(actual.analyticsId()).isEqualTo("analytics-1");
        verify(historyService).record(actual);
        verify(auditService).record(eq("analytics-1"), any(LearningAnalyticsContext.class), eq(outcome.result()));
        verify(metrics).recordReportGenerated(outcome.result());
    }

    @Test
    void generatePublishesAllFourLifecycleEventsInOrder() {
        stubEmptyHistoryFor(1L);
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());
        when(engine.generate(any(LearningAnalyticsContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(report());

        service.generate(1L);

        InOrder order = inOrder(eventPublisher);
        order.verify(eventPublisher).publishStarted(any(AnalyticsStartedEvent.class));
        order.verify(eventPublisher).publishGenerated(any(AnalyticsGeneratedEvent.class));
        order.verify(eventPublisher).publishStored(any(AnalyticsStoredEvent.class));
        order.verify(eventPublisher).publishCompleted(any(AnalyticsCompletedEvent.class));
    }

    @Test
    void previewBuildsReportWithoutPersistingOrPublishingEvents() {
        stubEmptyHistoryFor(1L);
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());
        when(engine.generate(any(LearningAnalyticsContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(report());

        LearningAnalyticsReport actual = service.preview(1L);

        assertThat(actual.analyticsId()).isEqualTo("analytics-1");
        verify(historyService, never()).record(any());
        verify(auditService, never()).record(any(), any(), any());
        verify(metrics, never()).recordReportGenerated(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(1L)).thenReturn(List.of(new AnalyticsHistory()));

        List<AnalyticsHistory> result = service.historyForStudent(1L);

        assertThat(result).hasSize(1);
        verify(historyService).forStudent(1L);
    }

    @Test
    void generateBuildsContextFromProfileAndAllSixHistoryRepositories() {
        StudentLearningProfile profile = new StudentLearningProfile();
        when(profileRepository.findByStudentId(1L)).thenReturn(Optional.of(profile));
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(diagnosisHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(behaviorRepository.findByStudentIdOrderByTimestampAsc(1L)).thenReturn(List.of());
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());
        when(engine.generate(any(LearningAnalyticsContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(report());

        service.preview(1L);

        verify(profileRepository).findByStudentId(1L);
        verify(tutorHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(interactionHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(feedbackHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(adaptationHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(diagnosisHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(behaviorRepository).findByStudentIdOrderByTimestampAsc(1L);
    }
}
