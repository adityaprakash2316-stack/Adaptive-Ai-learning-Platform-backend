package com.smart.tutor.recommendation.event;

public record RecommendationGeneratedEvent(String recommendationId, Long studentId, int itemCount) {
}
