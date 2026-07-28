package com.smart.tutor.event;

/**
 * Lesson Started Event (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Fires the first time a lesson is delivered for a given {@code tutorSessionId} -- mirroring
 * {@code ConversationStartedEvent}'s role as the one first-delivery event among otherwise
 * per-delivery events in Chapter 10B. Expected call shape: {@code new
 * LessonStartedEvent(content.lessonId(), tutorSessionId, content.studentId())}.
 */
public record LessonStartedEvent(String lessonId, String tutorSessionId, Long studentId) {
}
