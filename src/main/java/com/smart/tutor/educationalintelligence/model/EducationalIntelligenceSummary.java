package com.smart.tutor.educationalintelligence.model;

import java.util.List;
import java.util.Objects;

public record EducationalIntelligenceSummary(String headline, List<String> highlights) {

    public EducationalIntelligenceSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static EducationalIntelligenceSummary of(String headline, List<String> highlights) {
        return new EducationalIntelligenceSummary(headline, highlights);
    }
}
