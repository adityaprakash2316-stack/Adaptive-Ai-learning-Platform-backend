package com.smart.tutor.event;

/**
 * Tutor Response Generated Event (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>The seventh and last event named in the chapter brief's GENERATE EVENTS section, and the
 * only one describing a per-step occurrence rather than a session lifecycle transition -- fires
 * on every {@code AdaptiveTutorEngine#execute} call, in addition to whichever session-level event
 * that same call also warrants (e.g. a {@code START} action publishes both this event and {@link
 * TutorSessionStartedEvent}). {@code checkpoint} lets a listener react to evaluative steps
 * without inspecting the full {@code TutorResponse}. Expected call shape: {@code new
 * TutorResponseGeneratedEvent(outcome.session().tutorSessionId(),
 * outcome.result().tutorResponse().stepNumber(), outcome.result().tutorResponse().checkpoint())}.
 */
public record TutorResponseGeneratedEvent(String tutorSessionId, int stepNumber, boolean checkpoint) {
}
