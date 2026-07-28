package com.smart.tutor.execution;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.util.List;

/**
 * Execution Explanation (Chapter 9F -- Execution Plan Generator).
 *
 * <p>The itemized "why" behind an {@link ExecutionPlan} -- one {@code DecisionReason} per
 * finding {@link ExecutionFactory} surfaced while assembling the plan (e.g. {@code
 * EXECUTION_PLAN_CREATED}, {@code EXECUTION_PLAN_VALIDATION_FAILED}, {@code
 * EXECUTION_PLAN_LOW_STAGE_COVERAGE}). Mirrors {@code PlanningExplanation}'s shape exactly,
 * including the {@code DecisionReason.info}/{@code .warning} split {@code ExecutionAuditService}
 * (next batch) will count against when writing an {@code ExecutionAudit} row.
 *
 * <p><b>Note:</b> {@link #warningCount()} assumes {@code DecisionReason} exposes an {@code
 * isWarning()} accessor -- the same assumption {@code PlanningExplanation} makes in Chapter 9E,
 * flagged there for verification against the real {@code DecisionReason.java} once available.
 */
public record ExecutionExplanation(List<DecisionReason> findings) {

    public ExecutionExplanation {
        findings = findings == null ? List.of() : List.copyOf(findings);
    }

    public static ExecutionExplanation of(List<DecisionReason> findings) {
        return new ExecutionExplanation(findings);
    }

    public long warningCount() {
        return findings.stream().filter(DecisionReason::isWarning).count();
    }
}
