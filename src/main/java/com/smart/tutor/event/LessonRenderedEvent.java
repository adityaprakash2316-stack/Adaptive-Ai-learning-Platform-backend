package com.smart.tutor.event;

/**
 * Lesson Rendered Event (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Fires on every {@code LessonDeliveryEngine#deliver} call, mirroring {@code
 * ConversationMessageGeneratedEvent}'s role as the one per-delivery event among otherwise
 * per-lifecycle events in Chapter 10B. {@code lessonType} is carried as a {@code String} (the
 * {@code LessonContent.LessonType} enum's {@code name()}) rather than the domain enum type
 * itself, so this package never needs to depend on {@code com.smart.tutor.lesson} -- the same
 * wire-facing discipline {@code LessonDTO} follows for the same field. Expected call shape:
 * {@code new LessonRenderedEvent(content.lessonId(), tutorSessionId,
 * content.currentLesson().name(), state.deliveryCount())}.
 */
public record LessonRenderedEvent(
        String lessonId, String tutorSessionId, String lessonType, int deliveryNumber) {
}
