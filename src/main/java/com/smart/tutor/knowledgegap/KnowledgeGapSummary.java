package com.smart.tutor.knowledgegap;

import java.util.List;
import java.util.Objects;

public record KnowledgeGapSummary(String headline, List<String> highlights) {

    public KnowledgeGapSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static KnowledgeGapSummary of(String headline, List<String> highlights) {
        return new KnowledgeGapSummary(headline, highlights);
    }
}
