package com.smart.tutor.conversation.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

/**
 * Conversation Send Request (Chapter 10B -- Conversation Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/conversation/send} -- the tutor speaks first
 * (or continues) for an already-existing {@code TutorSession}, so nothing beyond that session's
 * ID is needed on the wire. {@code ConversationController} resolves {@link #tutorSessionId()} to
 * an actual {@code TutorSession} via {@code TutorSessionService#current} before calling {@code
 * ConversationService#send} -- this record itself never carries a {@code TutorSession}, mirroring
 * {@code TutorSessionActionRequest}'s own minimal shape from Chapter 10A.
 */
public record ConversationSendRequest(@NotBlank String tutorSessionId) {

    public ConversationSendRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
    }
}
