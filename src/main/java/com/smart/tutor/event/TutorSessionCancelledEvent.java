package com.smart.tutor.event;

/**
 * Tutor Session Cancelled Event (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Published once a session reaches the terminal {@code TutorStatus#CANCELLED} state via
 * {@code Action#CANCEL}. Carries {@code currentStep} rather than a completion percentage (unlike
 * {@link TutorSessionCompletedEvent}) since a cancelled session's value to a listener is knowing
 * how far tutoring got before it was stopped, not a percentage against a run that never
 * finished. No batch-1 call site exists yet for {@code Action#CANCEL} -- see {@code
 * TutorLifecycleManager}'s javadoc -- so this event is ready for a future {@code /cancel}
 * endpoint or {@code AdaptiveTutorService} method to publish. Expected call shape: {@code new
 * TutorSessionCancelledEvent(outcome.session().tutorSessionId(), outcome.result().currentStep())}.
 */
public record TutorSessionCancelledEvent(String tutorSessionId, int currentStep) {
}
