package com.smart.tutor.event;

/**
 * Tutor Session Completed Event (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Published once a session reaches the terminal {@code TutorStatus#COMPLETED} state via
 * {@code Action#END}. Carries {@code completionPercentage} rather than {@code currentStep}
 * (unlike {@link TutorSessionPausedEvent}/{@link TutorSessionResumedEvent}) because {@code
 * TutorLifecycleManager#applyEnd} always reports 100.0 for the step-position sense of progress,
 * whereas completion percentage is the field a listener actually needs to distinguish a full
 * run from an early {@link TutorSessionCancelledEvent}. Intended publish site: {@code
 * AdaptiveTutorService#end}, alongside the {@code TutorHistoryService#record} call. Expected
 * call shape: {@code new TutorSessionCompletedEvent(outcome.session().tutorSessionId(),
 * outcome.result().completionPercentage())}.
 */
public record TutorSessionCompletedEvent(String tutorSessionId, double completionPercentage) {
}
