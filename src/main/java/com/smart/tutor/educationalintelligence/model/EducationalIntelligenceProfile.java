package com.smart.tutor.educationalintelligence.model;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationSummary;
import com.smart.tutor.reflection.ReflectionSummary;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * The single unified educational profile produced by the Educational Intelligence Integration
 * Engine (Phase 5). This is the contract between the Spring Boot backend and the downstream
 * Python ML backend: every field here is either copied wholesale from an upstream engine's output
 * or derived through simple, transparent, non-ML combination logic (weighting/averaging/banding)
 * defined by {@link com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy}.
 *
 * <p>Nothing in this record -- or anywhere in this package -- performs neural inference, trains a
 * model, or duplicates the logic of the engines whose outputs it carries.
 */
public record EducationalIntelligenceProfile(
        String profileId,
        Long studentId,
        LearningAnalyticsReport learningAnalytics,
        PersonalizationProfile personalizationProfile,
        KnowledgeGapReport knowledgeGapProfile,
        RecommendationSummary recommendationSummary,
        DifficultyProfile difficultyProfile,
        LearningPathResult learningPath,
        ReflectionSummary reflectionSummary,
        EducationalScore educationalScore,
        LearningReadiness learningReadiness,
        EducationalIntelligenceMetadata metadata,
        EducationalIntelligenceSummary profileSummary,
        LocalDateTime timestamp) {

    public EducationalIntelligenceProfile {
        Objects.requireNonNull(profileId, "profileId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(learningAnalytics, "learningAnalytics");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");
        Objects.requireNonNull(knowledgeGapProfile, "knowledgeGapProfile");
        Objects.requireNonNull(recommendationSummary, "recommendationSummary");
        Objects.requireNonNull(difficultyProfile, "difficultyProfile");
        Objects.requireNonNull(learningPath, "learningPath");
        Objects.requireNonNull(reflectionSummary, "reflectionSummary");
        Objects.requireNonNull(educationalScore, "educationalScore");
        Objects.requireNonNull(learningReadiness, "learningReadiness");
        Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(profileSummary, "profileSummary");
        Objects.requireNonNull(timestamp, "timestamp");
    }

    public static EducationalIntelligenceProfile of(String profileId, Long studentId,
            LearningAnalyticsReport learningAnalytics, PersonalizationProfile personalizationProfile,
            KnowledgeGapReport knowledgeGapProfile, RecommendationSummary recommendationSummary,
            DifficultyProfile difficultyProfile, LearningPathResult learningPath,
            ReflectionSummary reflectionSummary, EducationalScore educationalScore,
            LearningReadiness learningReadiness, EducationalIntelligenceMetadata metadata,
            EducationalIntelligenceSummary profileSummary) {
        return new EducationalIntelligenceProfile(profileId, studentId, learningAnalytics, personalizationProfile,
                knowledgeGapProfile, recommendationSummary, difficultyProfile, learningPath, reflectionSummary,
                educationalScore, learningReadiness, metadata, profileSummary, LocalDateTime.now());
    }
}
