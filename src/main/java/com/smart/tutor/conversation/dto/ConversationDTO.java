package com.smart.tutor.conversation.dto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Conversation DTO (Chapter 10B -- Conversation Engine).
 *
 * <p>Wire shape for a {@code ConversationResponse}, produced by {@code ConversationMapper#toDto}
 * and returned from {@code POST /api/v1/conversation/send} and {@code POST
 * /api/v1/conversation/reply} (brief's GENERATE APIs section). Field-for-field the same shape as
 * {@code ConversationResponse}, flattened -- {@code messageType} and {@code conversationState} are
 * serialized as their enum {@code name()} rather than the domain enum types, the same way {@code
 * TutorDTO} avoids leaking {@code TutorStatus} onto the wire in Chapter 10A. Placed in {@code
 * com.smart.tutor.conversation.dto}, mirroring {@code TutorDTO}'s own placement in {@code
 * com.smart.tutor.adaptive.dto}.
 */
public record ConversationDTO(
        String conversationId,
        Long studentId,
        Long sessionId,
        String message,
        String messageType,
        String conversationState,
        int currentTutorStep,
        String expectedStudentAction,
        LocalDateTime timestamp) {

    public ConversationDTO {
        Objects.requireNonNull(conversationId, "conversationId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(messageType, "messageType");
        Objects.requireNonNull(conversationState, "conversationState");
        Objects.requireNonNull(expectedStudentAction, "expectedStudentAction");
    }
}
