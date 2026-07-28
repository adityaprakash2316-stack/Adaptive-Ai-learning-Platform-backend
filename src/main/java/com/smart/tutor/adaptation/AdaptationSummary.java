package com.smart.tutor.adaptation;

import java.util.List;
import java.util.Objects;

/**
 * Adaptation Summary (Chapter 10F -- Continuous Adaptation Engine).
 *
 * <p>A short, human-readable headline describing how a session's adaptation went, plus a small
 * list of supporting highlights -- the same "headline + highlights" shape {@code
 * InteractionSummary} and {@code ReflectionSummary} use elsewhere in this codebase.
 */
public record AdaptationSummary(String headline, List<String> highlights) {

    public AdaptationSummary {
        Objects.requireNonNull(headline, "headline");
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static AdaptationSummary of(String headline, List<String> highlights) {
        return new AdaptationSummary(headline, highlights);
    }
}
