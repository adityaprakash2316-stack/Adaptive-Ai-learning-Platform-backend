package com.smart.tutor.reasoning;

/**
 * Reasoning Summary (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * "Human-readable summary." A short headline plus one supporting
 * sentence per major reading in {@link ReasoningProfile} -- built once
 * by {@link ReasoningAnalyzer} from a profile it already computed, so
 * this class contains string templates only, never its own scoring
 * logic. Kept separate from {@link ReasoningExplanation} on purpose:
 * the summary is what a dashboard shows a teacher at a glance; the
 * explanation is the itemized "why," closer to a {@code
 * com.smart.tutor.decisioncontext.DecisionReason} list.
 */
public record ReasoningSummary(String headline, java.util.List<String> highlights) {
    public static ReasoningSummary of(String headline, java.util.List<String> highlights) {
        return new ReasoningSummary(headline, java.util.List.copyOf(highlights));
    }
}
