package com.smart.tutor.event;

/**
 * Execution Plan Validated Event (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Published by {@code ExecutionPlanService#generate} right after the generated event, once
 * the plan's already-computed {@code ExecutionValidation} result is known. {@code issueCount} is
 * the size of {@code ExecutionValidation#issues()} -- not just a boolean pass/fail -- so a
 * listener can tell a plan that failed on one issue apart from one that failed on several. Field
 * shape matches the call site already shipped in {@code ExecutionPlanService#generate}: {@code
 * new ExecutionPlanValidatedEvent(plan.executionPlanId(), plan.validation().valid(),
 * plan.validation().issues().size())}.
 */
public record ExecutionPlanValidatedEvent(String executionPlanId, boolean valid, int issueCount) {
}
