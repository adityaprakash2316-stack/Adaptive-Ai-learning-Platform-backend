package com.smart.tutor.recommendation;

import java.util.List;
import java.util.Objects;

public record RecommendationSummary(String headline, List<String> highlights) {

    public RecommendationSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static RecommendationSummary of(String headline, List<String> highlights) {
        return new RecommendationSummary(headline, highlights);
    }
}
