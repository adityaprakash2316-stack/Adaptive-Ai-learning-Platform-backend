package com.smart.tutor.feedback;
import java.util.List;
import java.util.Objects;
/**
 * Reflection Summary (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>A short, student-facing-safe headline describing one reflected tutoring session -- e.g.
 * "Completed 6 of 7 planned activities with good engagement" -- built by {@link FeedbackManager}
 * from a {@link ReflectionProfile} once {@link ReflectionAnalyzer} has produced it. Mirrors
 * {@code InteractionSummary}'s exact shape from Chapter 10D and {@code ExecutionSummary}'s from
 * Chapter 9F: one required {@link #headline()} plus an optional list of {@link #highlights()}.
 *
 * <p>Carried on {@link FeedbackResult} as its "Reflection Summary" field (chapter brief's OUTPUT
 * section) -- distinct from {@link #headline()} alone becoming {@code FeedbackResult}'s "Session
 * Summary" text, which {@link FeedbackGenerator} composes separately for a slightly different
 * audience (a wrap-up line versus this class's structured highlight list).
 */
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
