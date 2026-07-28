package com.smart.tutor.event;

/**
 * Execution Plan Generation Failed Event (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Published by {@code ExecutionPlanService#generate}'s catch block when generation throws --
 * whether that's {@code ExecutionPlanGenerator#generate} itself or {@code
 * ExecutionHistoryService}. {@code reason} is the failing exception's message, which may be
 * {@code null} for exceptions constructed without one; callers should treat a {@code null}
 * reason as "no further detail available" rather than a missing field, mirroring {@code
 * PlanningFailedEvent}'s own note in Chapter 9E. Field shape matches the call site already
 * shipped in {@code ExecutionPlanService#generate}: {@code new
 * ExecutionPlanGenerationFailedEvent(blueprint.studentId(), blueprint.sessionId(),
 * ex.getMessage())}.
 */
public record ExecutionPlanGenerationFailedEvent(Long studentId, Long sessionId, String reason) {
}
