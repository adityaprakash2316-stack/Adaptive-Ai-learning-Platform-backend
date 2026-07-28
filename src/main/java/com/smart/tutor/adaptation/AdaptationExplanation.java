package com.smart.tutor.adaptation;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.util.List;

/**
 * Adaptation Explanation (Chapter 10F -- Continuous Adaptation Engine).
 *
 * <p>The itemized "why" behind an {@link AdaptationResult} -- one {@link DecisionReason} per
 * finding {@link AdaptationFactory} surfaced while applying the adaptation (e.g. {@code
 * ADAPTATION_APPLIED}, {@code ADAPTATION_LOW_DATA_COMPLETENESS}, {@code
 * ADAPTATION_SIGNAL_DISAGREEMENT}). Mirrors {@code ExecutionExplanation} and {@code
 * PlanningExplanation}'s shape exactly, including the {@code DecisionReason.info}/{@code
 * .warning} split {@link #warningCount()} counts against.
 */
public record AdaptationExplanation(List<DecisionReason> findings) {

    public AdaptationExplanation {
        findings = findings == null ? List.of() : List.copyOf(findings);
    }

    public static AdaptationExplanation of(List<DecisionReason> findings) {
        return new AdaptationExplanation(findings);
    }

    public long warningCount() {
        return findings.stream().filter(DecisionReason::isWarning).count();
    }
}
