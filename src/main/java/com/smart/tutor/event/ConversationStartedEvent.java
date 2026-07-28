package com.smart.tutor.event;

/**
 * Conversation Started Event (Chapter 10B -- Conversation Engine).
 *
 * <p>First of the five conversation events named verbatim in the chapter brief's GENERATE EVENTS
 * section, mirroring {@code TutorSessionCreatedEvent}'s role as the earliest lifecycle event in
 * Chapter 10A. Intended publish site: {@code ConversationService#coordinate}, on the turn where
 * {@code ConversationState#turnCount()} is {@code 0} -- i.e. the very first message a given {@code
 * tutorSessionId} produces, whether via {@code POST /api/v1/conversation/send} or {@code /reply}.
 * Expected call shape: {@code new ConversationStartedEvent(response.conversationId(),
 * tutorSessionId, response.studentId())}.
 */
public record ConversationStartedEvent(String conversationId, String tutorSessionId, Long studentId) {
}
