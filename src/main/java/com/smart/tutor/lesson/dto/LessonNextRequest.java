package com.smart.tutor.lesson.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Objects;

/**
 * Lesson Next Request (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/lesson/next} -- re-delivers the lesson for
 * whichever execution step an already-existing {@code TutorSession} is now on, expected to be
 * called once the Adaptive Tutor Core has already advanced that session outside this package.
 * Identical shape to {@link LessonRenderRequest}, kept as a distinct type because the two
 * endpoints are semantically different actions per the chapter brief's GENERATE APIs section,
 * mirroring how {@code ConversationSendRequest} and {@code ConversationReplyRequest} remain
 * distinct types in Chapter 10B even where their fields overlap.
 */
public record LessonNextRequest(@NotBlank String tutorSessionId) {
    public LessonNextRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
    }
}
