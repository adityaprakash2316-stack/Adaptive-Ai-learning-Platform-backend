package com.smart.tutor.event;

/**
 * Planning Stored Event (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Published by {@code ExecutionPlanningService#plan} immediately after {@code
 * PlanningHistoryService#record} persists the {@code PlanningHistory} row for a freshly built
 * {@code PlanningBlueprint} -- before the audit row is written or metrics are updated.
 */
public record PlanningStoredEvent(String blueprintId, Long studentId) {
}
