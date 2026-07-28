package com.smart.tutor.event;

/**
 * Execution Plan Audited Event (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Published by {@code ExecutionPlanService#generate} last, once every finding on the plan's
 * {@code ExecutionExplanation} is known. {@code findingCount} is the total number of {@code
 * ExecutionExplanation} findings recorded for the plan (not just warnings) -- matching {@code
 * ExecutionAudit#getFindingCount()}, the same convention {@code PlanningAuditedEvent} follows in
 * Chapter 9E. Field shape matches the call site already shipped in {@code
 * ExecutionPlanService#generate}: {@code new ExecutionPlanAuditedEvent(plan.executionPlanId(),
 * plan.explanation().findings().size())}.
 *
 * <p><b>Note:</b> the Batch 1 {@code ExecutionPlanService} publishes this event without first
 * calling {@link com.smart.tutor.execution.ExecutionAuditService#record}, unlike Chapter 9E's
 * {@code ExecutionPlanningService}, which calls {@code PlanningAuditService#record} immediately
 * before publishing the equivalent {@code PlanningAuditedEvent}. Since {@code ExecutionPlanService}
 * is a completed module, that wiring gap is left for a future batch or an explicit follow-up
 * change rather than patched here -- see {@link com.smart.tutor.execution.ExecutionAuditService}'s
 * javadoc for the same note.
 */
public record ExecutionPlanAuditedEvent(String executionPlanId, int findingCount) {
}
