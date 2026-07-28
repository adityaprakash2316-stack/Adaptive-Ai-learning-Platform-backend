package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsSummary;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.model.PersonalizationHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.personalization.event.PersonalizationCompletedEvent;
import com.smart.tutor.personalization.event.PersonalizationEventPublisher;
import com.smart.tutor.personalization.event.PersonalizationProfileGeneratedEvent;
import com.smart.tutor.personalization.event.PersonalizationStartedEvent;
import com.smart.tutor.personalization.event.PersonalizationStoredEvent;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.FeedbackHistoryRepository;
import com.smart.tutor.repository.InteractionHistoryRepository;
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
class PersonalizationServiceTest {

    @Mock private PersonalizationEngine engine;
    @Mock private PersonalizationFactory factory;
    @Mock private PersonalizationHistoryService historyService;
    @Mock private PersonalizationAuditService auditService;
    @Mock private PersonalizationMetrics metrics;
    @Mock private PersonalizationEventPublisher eventPublisher;
    @Mock private LearningAnalyticsService analyticsService;
    @Mock private StudyPatternAnalyzer studyPatternAnalyzer;
    @Mock private StudentLearningProfileRepository profileRepository;
    @Mock private TutorHistoryRepository tutorHistoryRepository;
    @Mock private InteractionHistoryRepository interactionHistoryRepository;
    @Mock private FeedbackHistoryRepository feedbackHistoryRepository;
    @Mock private AdaptationHistoryRepository adaptationHistoryRepository;
    @Mock private StudentBehaviorRepository behaviorRepository;

    private PersonalizationService service;

    @BeforeEach
    void setUp() {
        service = new PersonalizationService(engine, factory, historyService, auditService, metrics, eventPublisher,
                analyticsService, studyPatternAnalyzer, profileRepository, tutorHistoryRepository, interactionHistoryRepository,
                feedbackHistoryRepository, adaptationHistoryRepository, behaviorRepository);
    }

    private void stubEmptyHistoryFor(Long studentId) {
        when(analyticsService.preview(studentId)).thenReturn(analyticsReport());
        when(profileRepository.findByStudentId(studentId)).thenReturn(Optional.empty());
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(behaviorRepository.findByStudentIdOrderByTimestampAsc(studentId)).thenReturn(List.of());
    }

    private LearningAnalyticsReport analyticsReport() {
        LearningStatistics stats = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.5),
                com.smart.tutor.analytics.LearningAnalyticsTrend.of("mastery", List.of()), 1);
        return LearningAnalyticsReport.of("analytics-1", 1L, LearningAnalyticsSummary.of("Headline", List.of()),
                stats, stats, stats, LearningAnalyticsScore.of(0.5), List.of(), List.of(), Map.of());
    }

    private PersonalizationResult result() {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(0.5);
        return new PersonalizationResult(
                new LearningStyleAnalyzer.Result(LearningStyleAnalyzer.Style.VISUAL, confidence, Map.of()),
                new StudyPatternAnalyzer.Result(StudyPatternAnalyzer.TimeOfDay.MORNING, 1.0, 20.0, 0.5, Map.of(), StudyPatternAnalyzer.TimeOfDay.MORNING, confidence),
                new PacePreferenceAnalyzer.Result(PacePreferenceAnalyzer.Pace.MODERATE, confidence, 0.5),
                new RevisionPreferenceAnalyzer.Result(RevisionPreferenceAnalyzer.RevisionFrequency.WEEKLY,
                        confidence, 50.0),
                new InteractionPreferenceAnalyzer.Result(InteractionPreferenceAnalyzer.InteractionStyle.PRACTICE_DRIVEN,
                        InteractionPreferenceAnalyzer.ExplanationStyle.DETAILED,
                        InteractionPreferenceAnalyzer.AssessmentStyle.QUIZ_BASED,
                        InteractionPreferenceAnalyzer.MotivationPattern.GOAL_ORIENTED, confidence, Map.of()),
                PersonalizationAnalyzer.Difficulty.BALANCED, List.of(), List.of());
    }

    private PersonalizationProfile profile() {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(0.5);
        PersonalizationSummary summary = PersonalizationSummary.of("Headline", List.of());
        return PersonalizationProfile.of("personalization-1-100", 1L, "VISUAL", "MODERATE", 20, "BALANCED",
                "DETAILED", "VISUAL", "WEEKLY", "QUIZ_BASED", "PRACTICE_DRIVEN", "GOAL_ORIENTED", confidence,
                List.of(), List.of(), summary);
    }

    @Test
    void generateBuildsContextRunsEngineAndPersistsHistoryAndAudit() {
        stubEmptyHistoryFor(1L);
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result());
        when(engine.generate(any(PersonalizationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(profile());

        PersonalizationProfile actual = service.generate(1L);

        assertThat(actual.profileId()).isEqualTo("personalization-1-100");
        verify(historyService).record(actual);
        verify(auditService).record(eq("personalization-1-100"), any(PersonalizationContext.class), eq(outcome.result()));
        verify(metrics).recordProfileGenerated(outcome.result());
    }

    @Test
    void generatePublishesAllFourLifecycleEventsInOrder() {
        stubEmptyHistoryFor(1L);
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result());
        when(engine.generate(any(PersonalizationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(profile());

        service.generate(1L);

        InOrder order = inOrder(eventPublisher);
        order.verify(eventPublisher).publishStarted(any(PersonalizationStartedEvent.class));
        order.verify(eventPublisher).publishProfileGenerated(any(PersonalizationProfileGeneratedEvent.class));
        order.verify(eventPublisher).publishStored(any(PersonalizationStoredEvent.class));
        order.verify(eventPublisher).publishCompleted(any(PersonalizationCompletedEvent.class));
    }

    @Test
    void previewBuildsProfileWithoutPersistingOrPublishingEvents() {
        stubEmptyHistoryFor(1L);
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result());
        when(engine.generate(any(PersonalizationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(profile());

        PersonalizationProfile actual = service.preview(1L);

        assertThat(actual.profileId()).isEqualTo("personalization-1-100");
        verify(historyService, never()).record(any());
        verify(auditService, never()).record(any(), any(), any());
        verify(metrics, never()).recordProfileGenerated(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(1L)).thenReturn(List.of(new PersonalizationHistory()));

        List<PersonalizationHistory> result = service.historyForStudent(1L);

        assertThat(result).hasSize(1);
        verify(historyService).forStudent(1L);
    }

    @Test
    void generateBuildsContextFromAnalyticsReportProfileAndAllFiveHistoryRepositories() {
        StudentLearningProfile profile = new StudentLearningProfile();
        when(analyticsService.preview(1L)).thenReturn(analyticsReport());
        when(profileRepository.findByStudentId(1L)).thenReturn(Optional.of(profile));
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(interactionHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(feedbackHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        when(behaviorRepository.findByStudentIdOrderByTimestampAsc(1L)).thenReturn(List.of());
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result());
        when(engine.generate(any(PersonalizationContext.class))).thenReturn(outcome);
        when(factory.build(any(), any(), any())).thenReturn(profile());

        service.preview(1L);

        verify(analyticsService).preview(1L);
        verify(profileRepository).findByStudentId(1L);
        verify(tutorHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(interactionHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(feedbackHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(adaptationHistoryRepository).findByStudentIdOrderByCreatedAtDesc(1L);
        verify(behaviorRepository).findByStudentIdOrderByTimestampAsc(1L);
    }
}
