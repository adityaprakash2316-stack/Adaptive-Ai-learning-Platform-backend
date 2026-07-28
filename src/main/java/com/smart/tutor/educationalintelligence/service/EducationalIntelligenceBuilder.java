package com.smart.tutor.educationalintelligence.service;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.difficulty.DifficultyAdaptationService;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.reflection.ReflectionReport;
import com.smart.tutor.reflection.SelfReflectionService;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Calls each upstream engine's read-only {@code preview} entry point (never {@code generate}, so
 * building an educational intelligence profile never itself triggers new history rows in any
 * upstream engine) and assembles the results into a single {@link EducationalIntelligenceContext}.
 *
 * <p>This is the only class in this package that talks to the seven upstream services directly --
 * everything downstream of it (validator, policy, factory, builders) works purely off the context
 * it produces.
 */
@Component
public class EducationalIntelligenceBuilder {

    private final LearningAnalyticsService analyticsService;
    private final PersonalizationService personalizationService;
    private final KnowledgeGapService knowledgeGapService;
    private final RecommendationService recommendationService;
    private final DifficultyAdaptationService difficultyAdaptationService;
    private final GoalLearningPathService learningPathService;
    private final SelfReflectionService reflectionService;

    public EducationalIntelligenceBuilder(LearningAnalyticsService analyticsService,
                                           PersonalizationService personalizationService,
                                           KnowledgeGapService knowledgeGapService,
                                           RecommendationService recommendationService,
                                           DifficultyAdaptationService difficultyAdaptationService,
                                           GoalLearningPathService learningPathService,
                                           SelfReflectionService reflectionService) {
        this.analyticsService = analyticsService;
        this.personalizationService = personalizationService;
        this.knowledgeGapService = knowledgeGapService;
        this.recommendationService = recommendationService;
        this.difficultyAdaptationService = difficultyAdaptationService;
        this.learningPathService = learningPathService;
        this.reflectionService = reflectionService;
    }

    public EducationalIntelligenceContext buildContext(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");

        LearningAnalyticsReport analyticsReport = analyticsService.preview(studentId);
        PersonalizationProfile personalizationProfile = personalizationService.preview(studentId);
        KnowledgeGapReport knowledgeGapReport = knowledgeGapService.preview(studentId);
        RecommendationResult recommendationResult = recommendationService.preview(studentId);
        DifficultyProfile difficultyProfile = difficultyAdaptationService.preview(studentId);
        LearningPathResult learningPathResult = learningPathService.preview(studentId);
        ReflectionReport reflectionReport = reflectionService.preview(studentId);

        return EducationalIntelligenceContext.from(studentId, analyticsReport, personalizationProfile,
                knowledgeGapReport, recommendationResult, difficultyProfile, learningPathResult, reflectionReport);
    }
}
