package com.smart.tutor.lesson.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Objects;

/**
 * Lesson Render Request (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/lesson/render} -- delivers the lesson for an
 * already-existing {@code TutorSession}'s current execution step, so nothing beyond that
 * session's ID is needed on the wire. {@code LessonController} resolves {@link #tutorSessionId()}
 * to an actual {@code TutorSession} via {@code TutorSessionService#current} before calling {@code
 * LessonDeliveryService#render} -- this record itself never carries a {@code TutorSession},
 * mirroring {@code ConversationSendRequest}'s own minimal shape from Chapter 10B.
 */
public record LessonRenderRequest(@NotBlank String tutorSessionId) {
    public LessonRenderRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
    }
}
