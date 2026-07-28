package com.smart.tutor.event;

/**
 * Conversation Message Generated Event (Chapter 10B -- Conversation Engine).
 *
 * <p>Fires on every {@code ConversationEngine#coordinate} call, mirroring {@code
 * TutorResponseGeneratedEvent}'s role as the one per-turn event among otherwise per-lifecycle
 * events in Chapter 10A. {@code messageType} is carried as a {@code String} (the {@code
 * ConversationMessageType} enum's {@code name()}) rather than the domain enum type itself, so this
 * package never needs to depend on {@code com.smart.tutor.conversation} -- the same wire-facing
 * discipline {@code ConversationDTO} follows for the same field. Expected call shape: {@code new
 * ConversationMessageGeneratedEvent(response.conversationId(), tutorSessionId,
 * response.messageType().name(), state.turnCount())}.
 */
public record ConversationMessageGeneratedEvent(
        String conversationId, String tutorSessionId, String messageType, int turnNumber) {
}
