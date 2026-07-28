package com.smart.tutor.recommendation;

import java.util.Objects;

public record RecommendationReason(RecommendationCategory category, String code, String description) {

    public RecommendationReason {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(description, "description");
        if (description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
    }

    public static RecommendationReason of(RecommendationCategory category, String code, String description) {
        return new RecommendationReason(category, code, description);
    }
}
