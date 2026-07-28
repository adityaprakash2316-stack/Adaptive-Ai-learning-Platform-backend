package com.smart.tutor.event;

/**
 * Feedback Started Event (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Fires the first time feedback is generated for a given {@code tutorSessionId} -- mirroring
 * {@code StudentInteractionStartedEvent}'s (Chapter 10D) and {@code ConversationStartedEvent}'s
 * (Chapter 10B) shared role as the one first-generation event among otherwise per-generation
 * events. Expected call shape: {@code new FeedbackStartedEvent(tutorSessionId, studentId,
 * sessionId)}.
 */
public record FeedbackStartedEvent(String tutorSessionId, Long studentId, Long sessionId) {
}
