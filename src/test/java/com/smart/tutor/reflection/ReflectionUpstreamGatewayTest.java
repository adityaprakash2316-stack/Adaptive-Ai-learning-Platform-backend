package com.smart.tutor.reflection;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Verifies {@link ReflectionUpstreamGateway} correctly delegates each
 * preview() call and returns the underlying value through the future --
 * this is the delegation contract only. The actual timeout/circuit-breaker/
 * retry behavior only activates through Spring's AOP proxy and is covered
 * separately by {@link ReflectionUpstreamResilienceIT}.
 */
@ExtendWith(MockitoExtension.class)
class ReflectionUpstreamGatewayTest {

    private static final Long STUDENT_ID = 1L;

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
    private GoalLearningPathService learningPathService;

    private ReflectionUpstreamGateway gateway;

    @BeforeEach
    void setUp() {
        gateway = new ReflectionUpstreamGateway(analyticsService, personalizationService, recommendationService,
                knowledgeGapService, difficultyAdaptationService, learningPathService, Runnable::run);
    }

    @Test
    void analyticsPreviewDelegatesToAnalyticsService() {
        when(analyticsService.preview(STUDENT_ID)).thenReturn(ReflectionTestFixtures.analyticsReport(STUDENT_ID));

        var result = gateway.analyticsPreview(STUDENT_ID).join();

        assertThat(result.studentId()).isEqualTo(STUDENT_ID);
    }

    @Test
    void personalizationPreviewDelegatesToPersonalizationService() {
        when(personalizationService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.personalizationProfile(STUDENT_ID));

        var result = gateway.personalizationPreview(STUDENT_ID).join();

        assertThat(result.studentId()).isEqualTo(STUDENT_ID);
    }

    @Test
    void recommendationPreviewDelegatesToRecommendationService() {
        when(recommendationService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.recommendationResult(STUDENT_ID, 0.6, 0.6));

        var result = gateway.recommendationPreview(STUDENT_ID).join();

        assertThat(result.studentId()).isEqualTo(STUDENT_ID);
    }

    @Test
    void knowledgeGapPreviewDelegatesToKnowledgeGapService() {
        when(knowledgeGapService.preview(STUDENT_ID)).thenReturn(ReflectionTestFixtures.knowledgeGapReport(STUDENT_ID));

        var result = gateway.knowledgeGapPreview(STUDENT_ID).join();

        assertThat(result.studentId()).isEqualTo(STUDENT_ID);
    }

    @Test
    void difficultyPreviewDelegatesToDifficultyAdaptationService() {
        when(difficultyAdaptationService.preview(STUDENT_ID)).thenReturn(
                ReflectionTestFixtures.difficultyProfile(STUDENT_ID, DifficultyLevel.MODERATE, 0.6, 0.6));

        var result = gateway.difficultyPreview(STUDENT_ID).join();

        assertThat(result.studentId()).isEqualTo(STUDENT_ID);
    }

    @Test
    void learningPathPreviewDelegatesToGoalLearningPathService() {
        when(learningPathService.preview(STUDENT_ID))
                .thenReturn(ReflectionTestFixtures.learningPathResult(STUDENT_ID, List.of(), List.of()));

        var result = gateway.learningPathPreview(STUDENT_ID).join();

        assertThat(result.studentId()).isEqualTo(STUDENT_ID);
    }
}
