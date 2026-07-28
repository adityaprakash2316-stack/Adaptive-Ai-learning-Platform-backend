package com.smart.tutor.event;

/**
 * Execution Plan Stored Event (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Published by {@code ExecutionPlanService#generate} immediately after {@code
 * ExecutionHistoryService#record} persists the {@code ExecutionHistory} row for a freshly built
 * {@code ExecutionPlan} -- before the audited event is published. Field shape matches the call
 * site already shipped in {@code ExecutionPlanService#generate}: {@code new
 * ExecutionPlanStoredEvent(plan.executionPlanId(), plan.studentId())}.
 */
public record ExecutionPlanStoredEvent(String executionPlanId, Long studentId) {
}
