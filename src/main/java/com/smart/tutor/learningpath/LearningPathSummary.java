package com.smart.tutor.learningpath;

import java.util.List;
import java.util.Objects;

public record LearningPathSummary(String headline, List<String> highlights) {

    public LearningPathSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static LearningPathSummary of(String headline, List<String> highlights) {
        return new LearningPathSummary(headline, highlights);
    }
}
