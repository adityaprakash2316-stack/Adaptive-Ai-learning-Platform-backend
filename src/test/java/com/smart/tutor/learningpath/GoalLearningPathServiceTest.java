package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.difficulty.DifficultyScore;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.event.LearningPathEventPublisher;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.repository.AdaptationHistoryRepository;
import com.smart.tutor.repository.StudentLearningProfileRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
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
class GoalLearningPathServiceTest {

    @Mock
    private GoalLearningPathEngine engine;

    @Mock
    private LearningPathFactory factory;

    @Mock
    private LearningPathHistoryService historyService;

    @Mock
    private LearningPathAuditService auditService;

    @Mock
    private LearningPathMetrics metrics;

    @Mock
    private LearningPathEventPublisher eventPublisher;

    @Mock
    private LearningAnalyticsService analyticsService;

    @Mock
    private PersonalizationService personalizationService;

    @Mock
    private RecommendationService recommendationService;

    @Mock
    private KnowledgeGapService knowledgeGapService;

    @Mock
    private DifficultyAdaptationService difficultyAdaptationService;

    @Mock
    private StudentLearningProfileRepository profileRepository;

    @Mock
    private TutorHistoryRepository tutorHistoryRepository;

    @Mock
    private AdaptationHistoryRepository adaptationHistoryRepository;

    private GoalLearningPathService service;

    @BeforeEach
    void setUp() {
        service = new GoalLearningPathService(engine, factory, historyService, auditService, metrics, eventPublisher,
                analyticsService, personalizationService, recommendationService, knowledgeGapService,
                difficultyAdaptationService, profileRepository, tutorHistoryRepository, adaptationHistoryRepository);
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
        when(personalizationProfile.preferredPace()).thenReturn("STEADY");
        when(personalizationProfile.preferredDifficulty()).thenReturn("MODERATE");
        when(personalizationProfile.motivationPattern()).thenReturn("ACHIEVEMENT");

        RecommendationResult recommendationResult = mock(RecommendationResult.class);
        when(recommendationResult.priority()).thenReturn(RecommendationResult.Priority.MEDIUM);
        when(recommendationResult.recommendedTopics()).thenReturn(List.of());
        when(recommendationResult.recommendedRevision()).thenReturn(List.of());

        KnowledgeGapReport knowledgeGapReport = mock(KnowledgeGapReport.class);
        when(knowledgeGapReport.severity()).thenReturn(KnowledgeGapScore.of(0.4));
        when(knowledgeGapReport.weakConcepts()).thenReturn(List.of());
        when(knowledgeGapReport.missingConcepts()).thenReturn(List.of());

        DifficultyProfile difficultyProfile = mock(DifficultyProfile.class);
        when(difficultyProfile.recommendedDifficulty()).thenReturn(DifficultyLevel.MODERATE);
        when(difficultyProfile.challengeScore()).thenReturn(DifficultyScore.of(0.5));

        when(analyticsService.preview(studentId)).thenReturn(analyticsReport);
        when(personalizationService.preview(studentId)).thenReturn(personalizationProfile);
        when(recommendationService.preview(studentId)).thenReturn(recommendationResult);
        when(knowledgeGapService.preview(studentId)).thenReturn(knowledgeGapReport);
        when(difficultyAdaptationService.preview(studentId)).thenReturn(difficultyProfile);
        when(profileRepository.findByStudentId(studentId)).thenReturn(Optional.empty());
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
        when(adaptationHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(List.of());
    }

    private LearningPathResult result() {
        LearningGoal goal = LearningGoal.of("goal-1", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of("Loops"), LearningGoalPriority.HIGH, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("headline",
                List.of()));
        LearningPathSummary summary = LearningPathSummary.of("headline", List.of());
        return LearningPathResult.of("learning-path-1", 1L, List.of(goal), roadmap, List.of(), List.of(),
                List.of("goal-1"), LocalDate.now().plusDays(7), summary);
    }

    @Test
    void generateBuildsContextRunsEngineStoresAndPublishesEvents() {
        stubContextBuild(1L);
        GoalRecommendation recommendation = mock(GoalRecommendation.class);
        when(recommendation.goals()).thenReturn(List.of());
        when(recommendation.milestones()).thenReturn(List.of());
        when(engine.plan(any(LearningPathContext.class))).thenReturn(recommendation);
        when(factory.build(any(), any(), any())).thenReturn(result());

        LearningPathResult result = service.generate(1L);

        assertThat(result.learningPathId()).isEqualTo("learning-path-1");
        verify(historyService).record(result);
        verify(auditService).record(eq("learning-path-1"), any(LearningPathContext.class), eq(recommendation));
        verify(metrics).recordGenerated(recommendation);
        verify(eventPublisher).publishStarted(any());
        verify(eventPublisher).publishGenerated(any());
        verify(eventPublisher).publishStored(any());
        verify(eventPublisher).publishCompleted(any());
    }

    @Test
    void previewBuildsResultWithoutStoringOrPublishing() {
        stubContextBuild(1L);
        GoalRecommendation recommendation = mock(GoalRecommendation.class);
        when(engine.plan(any(LearningPathContext.class))).thenReturn(recommendation);
        when(factory.build(any(), any(), any())).thenReturn(result());

        LearningPathResult result = service.preview(1L);

        assertThat(result.learningPathId()).isEqualTo("learning-path-1");
        verify(historyService, never()).record(any());
        verify(auditService, never()).record(any(), any(), any());
        verify(eventPublisher, never()).publishStarted(any());
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(1L)).thenReturn(List.of());

        List<LearningPathHistory> history = service.historyForStudent(1L);

        assertThat(history).isEmpty();
        verify(historyService).forStudent(1L);
    }

    @Test
    void generateRejectsNullStudentId() {
        assertThatThrownBy(() -> service.generate(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void previewRejectsNullStudentId() {
        assertThatThrownBy(() -> service.preview(null)).isInstanceOf(NullPointerException.class);
    }
}
