package com.smart.tutor.event;

/**
 * Lesson Completed Event (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Fires once a lesson delivery track reaches {@code LessonState.LessonPhase#COMPLETED} --
 * mirroring {@code ConversationCompletedEvent}'s exact role from Chapter 10B. Expected call
 * shape: {@code new LessonCompletedEvent(content.lessonId(), tutorSessionId,
 * state.deliveryCount())}.
 */
public record LessonCompletedEvent(String lessonId, String tutorSessionId, int deliveryNumber) {
}
