package com.smart.tutor.event;

/**
 * Planning Failed Event (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Published by {@code ExecutionPlanningService#plan}'s catch block when planning throws --
 * whether that's {@code ExecutionPlanningEngine#plan} itself, {@code PlanningHistoryService},
 * or {@code PlanningAuditService}. {@code reason} is the failing exception's message, which may
 * be {@code null} for exceptions constructed without one; callers should treat a {@code null}
 * reason as "no further detail available" rather than a missing field.
 */
public record PlanningFailedEvent(Long studentId, Long sessionId, String reason) {
}
