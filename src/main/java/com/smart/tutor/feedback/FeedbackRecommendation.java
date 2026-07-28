package com.smart.tutor.feedback;
import java.util.Objects;
/**
 * Feedback Recommendation (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Next Step Recommendation" and "Revision Suggestions" (chapter brief's GENERATE FEEDBACK
 * section) -- one concrete, already-worded suggestion for what the student should do next, built
 * by {@link FeedbackGenerator} from a {@link ReflectionProfile}. Deliberately a single
 * recommendation rather than a list: the brief's OUTPUT section names one "Next Recommendation"
 * field on {@link FeedbackResult}, not a collection, mirroring how {@link ReflectionSummary}
 * itself carries one required {@code headline} plus optional supporting detail rather than a
 * flat list of equally-weighted suggestions.
 *
 * <p>{@link #priority()} lets a future consumer (Chapter 10F -- Continuous Adaptation Engine, see
 * this chapter's documentation goal) distinguish a routine "review one example" nudge from a
 * {@link Priority#HIGH} "revisit this concept before continuing" suggestion, without parsing
 * {@link #recommendation()}'s free text.
 */
public record FeedbackRecommendation(String recommendation, String rationale, Priority priority) {
    public FeedbackRecommendation {
        Objects.requireNonNull(recommendation, "recommendation");
        Objects.requireNonNull(rationale, "rationale");
        Objects.requireNonNull(priority, "priority");
        if (recommendation.isBlank()) {
            throw new IllegalArgumentException("recommendation must not be blank");
        }
    }
    public static FeedbackRecommendation of(String recommendation, String rationale, Priority priority) {
        return new FeedbackRecommendation(recommendation, rationale, priority);
    }
    /** How strongly {@link FeedbackGenerator} believes this recommendation should be acted on
     * before the student moves further. Nested here rather than as a top-level file, mirroring
     * {@code ExecutionStep.Priority}'s own nested-enum convention in Chapter 9F for an enum that
     * only ever appears as one record's field type. */
    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }
}
