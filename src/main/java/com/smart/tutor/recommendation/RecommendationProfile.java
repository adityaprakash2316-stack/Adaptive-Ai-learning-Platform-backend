package com.smart.tutor.recommendation;

import java.util.List;
import java.util.Objects;

public record RecommendationProfile(
        TopicRecommendationGenerator.Result topics,
        PracticeRecommendationGenerator.Result practice,
        RevisionRecommendationGenerator.Result revision,
        ResourceRecommendationGenerator.Result resources,
        RecommendationScore overallScore,
        RecommendationConfidence overallConfidence,
        List<RecommendationReason> reasons) {

    public RecommendationProfile {
        Objects.requireNonNull(topics, "topics");
        Objects.requireNonNull(practice, "practice");
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(resources, "resources");
        Objects.requireNonNull(overallScore, "overallScore");
        Objects.requireNonNull(overallConfidence, "overallConfidence");
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }
}
