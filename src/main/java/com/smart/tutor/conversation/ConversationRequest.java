package com.smart.tutor.conversation;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Conversation Request (Chapter 10B -- Conversation Engine).
 *
 * <p>Wire-facing input for the brief's two write endpoints -- {@code POST
 * /api/v1/conversation/send} (via {@link #forSend}) and {@code POST /api/v1/conversation/reply}
 * (via {@link #forReply}) -- carrying only identifiers plus, for a reply, the student's raw
 * message text. Deliberately thin: the {@code ConversationController} (forward dependency, not
 * part of this batch) is expected to resolve {@code tutorSessionId} to an actual {@code
 * TutorSession} via the Adaptive Tutor Core before calling {@code ConversationService}, so this
 * record never needs to carry a {@code TutorSession} itself.
 *
 * <p>{@link #studentMessage()} is opaque text this chapter only ever passes through to {@link
 * ConversationContext#withStudentMessage(String)} -- never parsed, scored, or evaluated, per the
 * brief's IMPORTANT section ("Do NOT evaluate student answers").
 */
public record ConversationRequest(
        String tutorSessionId,
        Long studentId,
        Long sessionId,
        String studentMessage,
        LocalDateTime requestedAt) {

    public ConversationRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(requestedAt, "requestedAt");
    }

    /** {@code POST /api/v1/conversation/send} -- no student message, the tutor is speaking first. */
    public static ConversationRequest forSend(String tutorSessionId, Long studentId, Long sessionId) {
        return new ConversationRequest(tutorSessionId, studentId, sessionId, null, LocalDateTime.now());
    }

    /** {@code POST /api/v1/conversation/reply} -- {@code studentMessage} must be present and
     * non-blank; this chapter still never inspects its content beyond that. */
    public static ConversationRequest forReply(String tutorSessionId, Long studentId, Long sessionId,
                                                String studentMessage) {
        Objects.requireNonNull(studentMessage, "studentMessage");
        if (studentMessage.isBlank()) {
            throw new IllegalArgumentException("studentMessage must not be blank");
        }
        return new ConversationRequest(tutorSessionId, studentId, sessionId, studentMessage, LocalDateTime.now());
    }
}
