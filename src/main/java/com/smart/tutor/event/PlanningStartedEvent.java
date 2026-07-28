package com.smart.tutor.event;

/**
 * Planning Started Event (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Published by {@code ExecutionPlanningService#plan} before {@code
 * ExecutionPlanningEngine#plan} runs -- the first of the five planning lifecycle events named
 * in the chapter brief's GENERATE EVENTS section. Carries only what's known at that point:
 * whose plan this is and which upstream strategy it's being built from, since the blueprint
 * itself doesn't exist yet.
 */
public record PlanningStartedEvent(Long studentId, Long sessionId, String strategyId) {
}
