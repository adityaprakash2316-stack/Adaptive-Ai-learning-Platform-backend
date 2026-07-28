package com.smart.tutor.educationalintelligence.model;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.reflection.ReflectionReport;

import java.util.Objects;

/**
 * Carries the raw output of every upstream educational engine (11A-11G) for one student. This is
 * pure collection -- nothing in this record recomputes or reinterprets anything the upstream
 * engines already decided.
 */
public record EducationalIntelligenceContext(
        Long studentId,
        LearningAnalyticsReport analyticsReport,
        PersonalizationProfile personalizationProfile,
        KnowledgeGapReport knowledgeGapReport,
        RecommendationResult recommendationResult,
        DifficultyProfile difficultyProfile,
        LearningPathResult learningPathResult,
        ReflectionReport reflectionReport) {

    public EducationalIntelligenceContext {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");
        Objects.requireNonNull(knowledgeGapReport, "knowledgeGapReport");
        Objects.requireNonNull(recommendationResult, "recommendationResult");
        Objects.requireNonNull(difficultyProfile, "difficultyProfile");
        Objects.requireNonNull(learningPathResult, "learningPathResult");
        Objects.requireNonNull(reflectionReport, "reflectionReport");
    }

    public static EducationalIntelligenceContext from(Long studentId, LearningAnalyticsReport analyticsReport,
            PersonalizationProfile personalizationProfile, KnowledgeGapReport knowledgeGapReport,
            RecommendationResult recommendationResult, DifficultyProfile difficultyProfile,
            LearningPathResult learningPathResult, ReflectionReport reflectionReport) {
        return new EducationalIntelligenceContext(studentId, analyticsReport, personalizationProfile,
                knowledgeGapReport, recommendationResult, difficultyProfile, learningPathResult, reflectionReport);
    }
}
