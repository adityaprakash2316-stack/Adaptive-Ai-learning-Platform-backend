package com.smart.tutor.event;

/**
 * Execution Plan Generated Event (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Published by {@code ExecutionPlanService#generate} immediately after {@code
 * ExecutionPlanGenerator#generate} returns a finished {@code ExecutionPlan} -- before validation
 * results are published, before the plan is stored, and before it's audited. Field shape matches
 * the call site already shipped in {@code ExecutionPlanService#generate}: {@code new
 * ExecutionPlanGeneratedEvent(plan.executionPlanId(), plan.studentId(), plan.steps().size())}.
 */
public record ExecutionPlanGeneratedEvent(String executionPlanId, Long studentId, int stepCount) {
}
