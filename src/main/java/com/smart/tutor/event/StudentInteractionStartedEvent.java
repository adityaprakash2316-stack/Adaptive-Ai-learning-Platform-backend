package com.smart.tutor.event;

/**
 * Student Interaction Started Event (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Fires the first time a response is evaluated for a given {@code tutorSessionId} --
 * mirroring {@code ConversationStartedEvent}'s (Chapter 10B) and {@code LessonStartedEvent}'s
 * (Chapter 10C) shared role as the one first-evaluation event among otherwise per-evaluation
 * events. Expected call shape: {@code new StudentInteractionStartedEvent(tutorSessionId,
 * studentId, sessionId)}.
 */
public record StudentInteractionStartedEvent(String tutorSessionId, Long studentId, Long sessionId) {
}
