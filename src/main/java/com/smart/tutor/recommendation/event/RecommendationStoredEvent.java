package com.smart.tutor.recommendation.event;

public record RecommendationStoredEvent(String recommendationId, Long studentId) {
}
