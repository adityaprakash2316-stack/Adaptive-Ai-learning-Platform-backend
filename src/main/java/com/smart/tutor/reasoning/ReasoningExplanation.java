package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.util.List;

/**
 * Reasoning Explanation (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * The itemized "why" behind a {@link ReasoningResult} -- one entry per
 * notable signal {@link ReasoningAnalyzer} used (e.g. "mastery trend is
 * positive," "no memory data yet," "hint dependency is high"). Reuses
 * {@link DecisionReason} (code + message + severity) rather than
 * inventing a near-duplicate type -- the chapter brief says not to
 * modify DecisionContext/Decision Rules/Decision Policies, but reusing
 * an existing, already-tested value type from that package is
 * composition, not modification, and keeps this package's "reason" shape
 * consistent with Chapter 9A's for anything downstream that already
 * knows how to render a DecisionReason.
 */
public record ReasoningExplanation(List<DecisionReason> findings) {
    public static ReasoningExplanation of(List<DecisionReason> findings) {
        return new ReasoningExplanation(List.copyOf(findings));
    }
    public static ReasoningExplanation empty() {
        return new ReasoningExplanation(List.of());
    }
}
