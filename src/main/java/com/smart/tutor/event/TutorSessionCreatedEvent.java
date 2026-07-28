package com.smart.tutor.event;

/**
 * Tutor Session Created Event (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>First of the seven tutor lifecycle events named verbatim in the chapter brief's GENERATE
 * EVENTS section, mirroring {@code ExecutionPlanGenerationStartedEvent}'s role as the earliest
 * event in its own chapter's lifecycle. Intended publish site: {@code
 * TutorSessionManager#create}, immediately after {@code TutorSession.create(context)} allocates
 * a brand-new session in {@code TutorStatus#CREATED} -- before {@code Action#START} has run, so
 * only the identifiers known at allocation time are carried. Expected call shape: {@code new
 * TutorSessionCreatedEvent(session.tutorSessionId(), session.studentId())}.
 */
public record TutorSessionCreatedEvent(String tutorSessionId, Long studentId) {
}
