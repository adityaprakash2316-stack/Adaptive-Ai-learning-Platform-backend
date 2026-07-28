package com.smart.tutor.recommendation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record RecommendationResult(
        String recommendationId,
        Long studentId,
        List<TopicRecommendationGenerator.Item> recommendedTopics,
        List<PracticeRecommendationGenerator.Item> recommendedPractice,
        List<RevisionRecommendationGenerator.Item> recommendedRevision,
        List<ResourceRecommendationGenerator.Item> recommendedResources,
        Priority priority,
        RecommendationScore score,
        RecommendationConfidence confidence,
        List<RecommendationReason> reasons,
        RecommendationSummary summary,
        LocalDateTime timestamp) {

    public RecommendationResult {
        Objects.requireNonNull(recommendationId, "recommendationId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(priority, "priority");
        Objects.requireNonNull(score, "score");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(summary, "summary");
        Objects.requireNonNull(timestamp, "timestamp");
        recommendedTopics = recommendedTopics == null ? List.of() : List.copyOf(recommendedTopics);
        recommendedPractice = recommendedPractice == null ? List.of() : List.copyOf(recommendedPractice);
        recommendedRevision = recommendedRevision == null ? List.of() : List.copyOf(recommendedRevision);
        recommendedResources = recommendedResources == null ? List.of() : List.copyOf(recommendedResources);
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }

    public static RecommendationResult of(String recommendationId, Long studentId,
                                           List<TopicRecommendationGenerator.Item> recommendedTopics,
                                           List<PracticeRecommendationGenerator.Item> recommendedPractice,
                                           List<RevisionRecommendationGenerator.Item> recommendedRevision,
                                           List<ResourceRecommendationGenerator.Item> recommendedResources,
                                           Priority priority, RecommendationScore score,
                                           RecommendationConfidence confidence, List<RecommendationReason> reasons,
                                           RecommendationSummary summary) {
        return new RecommendationResult(recommendationId, studentId, recommendedTopics, recommendedPractice,
                recommendedRevision, recommendedResources, priority, score, confidence, reasons, summary,
                LocalDateTime.now());
    }

    public enum Priority { LOW, MEDIUM, HIGH }
}
