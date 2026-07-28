package com.smart.tutor.educationalintelligence.dto;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.educationalintelligence.model.EducationalScore;
import com.smart.tutor.educationalintelligence.model.LearningReadiness;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationSummary;
import com.smart.tutor.reflection.ReflectionSummary;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record EducationalIntelligenceDTO(
        String profileId,
        Long studentId,
        LearningAnalyticsReport learningAnalytics,
        PersonalizationProfile personalizationProfile,
        KnowledgeGapReport knowledgeGapProfile,
        RecommendationSummary recommendationSummary,
        DifficultyProfile difficultyProfile,
        LearningPathResult learningPath,
        ReflectionSummary reflectionSummary,
        double educationalScoreValue,
        EducationalScore.Band educationalScoreBand,
        LearningReadiness learningReadiness,
        List<String> dataSourcesUsed,
        Map<String, String> sourceProfileIds,
        double confidenceCompletenessRatio,
        String headline,
        List<String> highlights,
        LocalDateTime timestamp) {

    public EducationalIntelligenceDTO {
        Objects.requireNonNull(profileId, "profileId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(educationalScoreBand, "educationalScoreBand");
        Objects.requireNonNull(learningReadiness, "learningReadiness");
        Objects.requireNonNull(headline, "headline");
        Objects.requireNonNull(timestamp, "timestamp");
        dataSourcesUsed = dataSourcesUsed == null ? List.of() : List.copyOf(dataSourcesUsed);
        sourceProfileIds = sourceProfileIds == null ? Map.of() : Map.copyOf(sourceProfileIds);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
