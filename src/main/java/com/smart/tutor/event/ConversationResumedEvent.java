package com.smart.tutor.event;

/**
 * Conversation Resumed Event (Chapter 10B -- Conversation Engine).
 *
 * <p>Published once a paused conversation's {@code ConversationState} moves back to {@code
 * ConversationPhase#ACTIVE}. Mirrors {@link ConversationPausedEvent}'s shape exactly, the same way
 * {@code TutorSessionResumedEvent} mirrors {@code TutorSessionPausedEvent} in Chapter 10A.
 * Expected call shape: {@code new ConversationResumedEvent(response.conversationId(),
 * tutorSessionId, state.turnCount())}.
 */
public record ConversationResumedEvent(String conversationId, String tutorSessionId, int turnNumber) {
}
