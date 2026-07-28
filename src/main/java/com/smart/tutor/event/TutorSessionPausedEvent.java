package com.smart.tutor.event;

/**
 * Tutor Session Paused Event (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Published once a session transitions to {@code TutorStatus#PAUSED} via {@code Action#PAUSE}.
 * Carries {@code currentStep} (one-based, matching {@code TutorResult#currentStep()}'s own
 * convention) rather than a full state snapshot, since a listener only needs to know where
 * tutoring stopped, not re-derive the whole session. Intended publish site: {@code
 * AdaptiveTutorService#pause}. Expected call shape: {@code new
 * TutorSessionPausedEvent(outcome.session().tutorSessionId(), outcome.result().currentStep())}.
 */
public record TutorSessionPausedEvent(String tutorSessionId, int currentStep) {
}
