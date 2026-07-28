package com.smart.tutor.event;

/**
 * Conversation Completed Event (Chapter 10B -- Conversation Engine).
 *
 * <p>Published once a conversation's {@code ConversationState} reaches the terminal {@code
 * ConversationPhase#COMPLETED} -- i.e. a {@code SESSION_CLOSING} message has actually been sent,
 * not merely when the underlying {@code TutorSession} itself ends (see {@code ConversationState}'s
 * own javadoc on this distinction). Mirrors {@code TutorSessionCompletedEvent}'s role from Chapter
 * 10A, carrying {@code turnNumber} as its one summary statistic rather than a completion
 * percentage, since a conversation's natural measure of length is turns exchanged, not steps
 * completed. Expected call shape: {@code new ConversationCompletedEvent(response.conversationId(),
 * tutorSessionId, state.turnCount())}.
 */
public record ConversationCompletedEvent(String conversationId, String tutorSessionId, int turnNumber) {
}
