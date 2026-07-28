package com.smart.tutor.event;

/**
 * Tutor Session Started Event (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Published once {@code AdaptiveTutorEngine#execute} has driven a session through {@code
 * Action#START} (the {@code CREATED -> INITIALIZED -> RUNNING} double hop {@code
 * TutorLifecycleManager#applyStart} performs). Intended publish site: {@code
 * AdaptiveTutorService#start}, right after {@code TutorSessionManager#save} persists the updated
 * session. Expected call shape: {@code new TutorSessionStartedEvent(outcome.session()
 * .tutorSessionId(), outcome.session().studentId())}.
 */
public record TutorSessionStartedEvent(String tutorSessionId, Long studentId) {
}
