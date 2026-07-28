package com.smart.tutor.event;

/**
 * Tutor Session Resumed Event (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Published once a session transitions back to {@code TutorStatus#RUNNING} via {@code
 * Action#RESUME}. Mirrors {@link TutorSessionPausedEvent}'s shape exactly -- {@code currentStep}
 * is the same one-based step the session resumed at, unchanged by the resume action itself since
 * {@code TutorLifecycleManager#applyResume} carries {@code currentStepIndex} forward without
 * advancing it. Intended publish site: {@code AdaptiveTutorService#resume}. Expected call shape:
 * {@code new TutorSessionResumedEvent(outcome.session().tutorSessionId(),
 * outcome.result().currentStep())}.
 */
public record TutorSessionResumedEvent(String tutorSessionId, int currentStep) {
}
