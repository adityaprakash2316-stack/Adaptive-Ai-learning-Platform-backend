package com.smart.tutor.event;

/**
 * Execution Plan Generation Started Event (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Published by {@code ExecutionPlanService#generate} before {@code
 * ExecutionPlanGenerator#generate} runs -- the first of the six execution-plan lifecycle events
 * named in the chapter brief's GENERATE EVENTS section. Carries only what's known at that point:
 * whose plan this is and which upstream blueprint it's being built from, since the {@code
 * ExecutionPlan} itself doesn't exist yet. Field shape matches the call site already shipped in
 * {@code ExecutionPlanService#generate}: {@code new ExecutionPlanGenerationStartedEvent(blueprint.studentId(),
 * blueprint.sessionId(), blueprint.blueprintId())}.
 */
public record ExecutionPlanGenerationStartedEvent(Long studentId, Long sessionId, String blueprintId) {
}
