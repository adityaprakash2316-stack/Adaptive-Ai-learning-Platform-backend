package com.smart.tutor.planning;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.util.List;

/**
 * Planning Explanation (Chapter 9E -- Execution Planning Engine).
 *
 * <p>The itemized "why" behind a {@link PlanningBlueprint} -- one {@code DecisionReason} per
 * finding {@link PlanningFactory} surfaced while assembling the blueprint (e.g. {@code
 * PLAN_CREATED}, {@code PLAN_UNRELIABLE_STRATEGY}, {@code PLAN_ALTERNATIVES_AVAILABLE}).
 * Mirrors {@code StrategyExplanation}'s shape exactly, including the {@code
 * DecisionReason.info}/{@code .warning} split {@link PlanningAuditService} counts against when
 * writing a {@code PlanningAudit} row.
 *
 * <p><b>Note:</b> {@link #warningCount()} assumes {@code DecisionReason} exposes an {@code
 * isWarning()} accessor, inferred from {@code StrategyAuditServiceTest} (which exercises a
 * service that counts warning findings, but whose own source wasn't in this batch). Verify
 * against the real {@code DecisionReason.java} once available and adjust this one call site if
 * the accessor is named differently.
 */
public record PlanningExplanation(List<DecisionReason> findings) {

    public PlanningExplanation {
        findings = findings == null ? List.of() : List.copyOf(findings);
    }

    public static PlanningExplanation of(List<DecisionReason> findings) {
        return new PlanningExplanation(findings);
    }

    public long warningCount() {
        return findings.stream().filter(DecisionReason::isWarning).count();
    }
}
