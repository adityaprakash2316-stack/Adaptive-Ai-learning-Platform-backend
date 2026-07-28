package com.smart.tutor.reflection;

import java.util.List;
import java.util.Objects;

public record ReflectionSummary(String headline, List<String> highlights) {

    public ReflectionSummary {
        Objects.requireNonNull(headline, "headline");
        if (headline.isBlank()) {
            throw new IllegalArgumentException("headline must not be blank");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static ReflectionSummary of(String headline, List<String> highlights) {
        return new ReflectionSummary(headline, highlights);
    }
}
