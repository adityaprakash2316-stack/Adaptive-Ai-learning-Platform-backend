package com.smart.tutor.conversation.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

/**
 * Conversation Reply Request (Chapter 10B -- Conversation Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/conversation/reply} -- carries the existing
 * {@link #tutorSessionId()} plus the student's raw {@link #studentMessage()} text. {@code
 * ConversationController} resolves {@code tutorSessionId} to a {@code TutorSession} via {@code
 * TutorSessionService#current}, then builds the domain-level {@code ConversationRequest} via
 * {@code ConversationRequest#forReply} using that session's own {@code studentId}/{@code
 * sessionId} -- this wire record deliberately does not carry either, so a caller can never send a
 * mismatched student/session pair for an existing tutor session.
 *
 * <p>{@link #studentMessage()} is opaque text this chapter only ever passes through -- never
 * parsed, scored, or evaluated, per the chapter brief's IMPORTANT section ("Do NOT evaluate
 * student answers").
 */
public record ConversationReplyRequest(@NotBlank String tutorSessionId, @NotBlank String studentMessage) {

    public ConversationReplyRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentMessage, "studentMessage");
    }
}
