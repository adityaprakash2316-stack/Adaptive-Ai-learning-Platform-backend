package com.smart.tutor.event;

/**
 * Conversation Paused Event (Chapter 10B -- Conversation Engine).
 *
 * <p>Published once a conversation's {@code ConversationState} moves to {@code
 * ConversationPhase#PAUSED} -- distinct from a {@code TutorSessionPausedEvent} (Chapter 10A),
 * since a conversation can be paused independently of the underlying {@code TutorSession}'s own
 * lifecycle (e.g. the student steps away mid-dialogue while the tutoring session itself is still
 * {@code RUNNING}). Carries {@code turnNumber} rather than a full state snapshot, the same
 * minimal-payload convention {@code TutorSessionPausedEvent} follows. Expected call shape: {@code
 * new ConversationPausedEvent(response.conversationId(), tutorSessionId, state.turnCount())}.
 */
public record ConversationPausedEvent(String conversationId, String tutorSessionId, int turnNumber) {
}
