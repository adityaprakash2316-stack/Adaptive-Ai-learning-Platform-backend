package com.smart.tutor.interaction;

import java.util.List;
import java.util.Objects;

/**
 * Interaction Explanation (Chapter 10D -- Student Interaction Engine).
 *
 * <p>The factor-by-factor reasoning behind one {@link InteractionEvaluation} -- distinct from the
 * chapter-9 Explainability Engine, which explains <em>reasoning and strategy decisions</em>; this
 * class explains only "why did this one interaction score the way it did" (e.g. "answered within
 * the expected time window", "no self-reported confidence supplied, inferred from timing", "third
 * consecutive incorrect attempt"). {@link #reasons()} lists each contributing factor as a short,
 * already-worded string, in the order {@link InteractionAnalyzer} evaluated them, so nothing
 * downstream has to re-derive *why* a score landed where it did from the raw numbers alone.
 *
 * <p>Not currently attached to {@link InteractionResult} -- the brief's OUTPUT section lists a
 * fixed field set that does not include it, mirroring how {@code LessonContent} and {@code
 * ConversationResponse} both omit any reasoning trace of their own in Chapters 10B/10C. Retained
 * as a standalone value {@link InteractionManager} can hand to {@link InteractionAudit} or a
 * future explainability consumer without widening {@link InteractionResult} itself.
 */
public record InteractionExplanation(List<String> reasons) {

    public InteractionExplanation {
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }

    public static InteractionExplanation of(List<String> reasons) {
        return new InteractionExplanation(reasons);
    }

    public static InteractionExplanation empty() {
        return new InteractionExplanation(List.of());
    }

    public InteractionExplanation withReason(String reason) {
        Objects.requireNonNull(reason, "reason");
        List<String> next = new java.util.ArrayList<>(reasons);
        next.add(reason);
        return new InteractionExplanation(next);
    }
}
