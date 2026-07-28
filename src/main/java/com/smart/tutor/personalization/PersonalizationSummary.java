package com.smart.tutor.personalization;

import java.util.List;
import java.util.Objects;

public record PersonalizationSummary(String headline, List<String> highlights) {

    public PersonalizationSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static PersonalizationSummary of(String headline, List<String> highlights) {
        return new PersonalizationSummary(headline, highlights);
    }
}
