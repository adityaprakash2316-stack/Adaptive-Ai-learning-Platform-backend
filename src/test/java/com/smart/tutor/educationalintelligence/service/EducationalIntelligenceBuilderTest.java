package com.smart.tutor.educationalintelligence.service;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.reflection.SelfReflectionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EducationalIntelligenceBuilderTest {

    @Mock
    private LearningAnalyticsService analyticsService;
    @Mock
    private PersonalizationService personalizationService;
    @Mock
    private KnowledgeGapService knowledgeGapService;
    @Mock
    private RecommendationService recommendationService;
    @Mock
    private DifficultyAdaptationService difficultyAdaptationService;
    @Mock
    private GoalLearningPathService learningPathService;
    @Mock
    private SelfReflectionService reflectionService;

    @Test
    void buildContextCallsOnlyThePreviewEntryPointOfEveryUpstreamEngine() {
        EducationalIntelligenceBuilder builder = new EducationalIntelligenceBuilder(analyticsService,
                personalizationService, knowledgeGapService, recommendationService, difficultyAdaptationService,
                learningPathService, reflectionService);

        Long studentId = 21L;
        when(analyticsService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.analyticsReport(studentId, 0.6));
        when(personalizationService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.personalizationProfile(studentId, 0.6));
        when(knowledgeGapService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.knowledgeGapReport(studentId, 0.4, 0.6));
        when(recommendationService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.recommendationResult(studentId, 0.6, 0.6));
        when(difficultyAdaptationService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.difficultyProfile(studentId, 0.6, 0.6));
        when(learningPathService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.learningPathResult(studentId));
        when(reflectionService.preview(studentId))
                .thenReturn(EducationalIntelligenceTestFixtures.reflectionReport(studentId, 0.6, 0.6));

        EducationalIntelligenceContext context = builder.buildContext(studentId);

        assertThat(context.studentId()).isEqualTo(studentId);
        assertThat(context.analyticsReport()).isNotNull();
        assertThat(context.personalizationProfile()).isNotNull();
        assertThat(context.knowledgeGapReport()).isNotNull();
        assertThat(context.recommendationResult()).isNotNull();
        assertThat(context.difficultyProfile()).isNotNull();
        assertThat(context.learningPathResult()).isNotNull();
        assertThat(context.reflectionReport()).isNotNull();

        verify(analyticsService).preview(studentId);
        verify(personalizationService).preview(studentId);
        verify(knowledgeGapService).preview(studentId);
        verify(recommendationService).preview(studentId);
        verify(difficultyAdaptationService).preview(studentId);
        verify(learningPathService).preview(studentId);
        verify(reflectionService).preview(studentId);
    }
}
