package com.smart.tutor.recommendation.dto;

import jakarta.validation.constraints.NotNull;

public record RecommendationGenerateRequest(@NotNull Long studentId) {
}
