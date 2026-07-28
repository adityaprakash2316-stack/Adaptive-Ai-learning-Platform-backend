package com.smart.tutor.recommendation.dto;

import com.smart.tutor.recommendation.PracticeRecommendationGenerator;
import com.smart.tutor.recommendation.RecommendationConfidence;
import com.smart.tutor.recommendation.RecommendationReason;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationScore;
import com.smart.tutor.recommendation.ResourceRecommendationGenerator;
import com.smart.tutor.recommendation.RevisionRecommendationGenerator;
import com.smart.tutor.recommendation.TopicRecommendationGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record RecommendationDTO(
        String recommendationId,
        Long studentId,
        List<TopicRecommendationGenerator.Item> recommendedTopics,
        List<PracticeRecommendationGenerator.Item> recommendedPractice,
        List<RevisionRecommendationGenerator.Item> recommendedRevision,
        List<ResourceRecommendationGenerator.Item> recommendedResources,
        RecommendationResult.Priority priority,
        double scoreValue,
        RecommendationScore.Band scoreBand,
        double confidenceValue,
        RecommendationConfidence.Band confidenceBand,
        List<RecommendationReason> reasons,
        String headline,
        List<String> highlights,
        LocalDateTime timestamp) {

    public RecommendationDTO {
        Objects.requireNonNull(recommendationId, "recommendationId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(priority, "priority");
        Objects.requireNonNull(scoreBand, "scoreBand");
        Objects.requireNonNull(confidenceBand, "confidenceBand");
        Objects.requireNonNull(headline, "headline");
        Objects.requireNonNull(timestamp, "timestamp");
        recommendedTopics = recommendedTopics == null ? List.of() : List.copyOf(recommendedTopics);
        recommendedPractice = recommendedPractice == null ? List.of() : List.copyOf(recommendedPractice);
        recommendedRevision = recommendedRevision == null ? List.of() : List.copyOf(recommendedRevision);
        recommendedResources = recommendedResources == null ? List.of() : List.copyOf(recommendedResources);
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }
}
