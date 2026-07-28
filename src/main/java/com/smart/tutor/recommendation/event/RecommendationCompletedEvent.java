package com.smart.tutor.recommendation.event;

public record RecommendationCompletedEvent(String recommendationId, Long studentId) {
}
