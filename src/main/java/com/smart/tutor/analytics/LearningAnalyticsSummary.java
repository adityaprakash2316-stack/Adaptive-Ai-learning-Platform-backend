package com.smart.tutor.analytics;

import java.util.List;
import java.util.Objects;

public record LearningAnalyticsSummary(String headline, List<String> highlights) {

    public LearningAnalyticsSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static LearningAnalyticsSummary of(String headline, List<String> highlights) {
        return new LearningAnalyticsSummary(headline, highlights);
    }
}
