package com.smart.tutor.event;

/**
 * Feedback Delivered Event (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Fires once a fully-assembled {@code FeedbackResult} has been handed back to its caller (a
 * future {@code FeedbackController} response) -- distinct from {@link FeedbackGeneratedEvent},
 * which marks the moment content was computed, the same "computed" vs. "delivered" distinction
 * {@code TutorResponseGeneratedEvent} draws relative to {@code TurnCompletedEvent} in Chapter
 * 10B. Expected call shape: {@code new FeedbackDeliveredEvent(feedbackId, tutorSessionId,
 * studentId, sessionId)}.
 */
public record FeedbackDeliveredEvent(String feedbackId, String tutorSessionId, Long studentId, Long sessionId) {
}
