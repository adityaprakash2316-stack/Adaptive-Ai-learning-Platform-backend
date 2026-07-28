package com.smart.tutor.difficulty;

import java.util.List;
import java.util.Objects;

public record DifficultySummary(String headline, List<String> highlights) {

    public DifficultySummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static DifficultySummary of(String headline, List<String> highlights) {
        return new DifficultySummary(headline, highlights);
    }
}
