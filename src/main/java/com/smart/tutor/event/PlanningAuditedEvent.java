package com.smart.tutor.event;

/**
 * Planning Audited Event (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Published by {@code ExecutionPlanningService#plan} immediately after {@code
 * PlanningAuditService#record} persists the {@code PlanningAudit} row. {@code findingCount} is
 * the total number of {@code PlanningExplanation} findings recorded for the blueprint (not just
 * warnings) -- matching {@code PlanningAudit#getFindingCount()}.
 */
public record PlanningAuditedEvent(String blueprintId, int findingCount) {
}
