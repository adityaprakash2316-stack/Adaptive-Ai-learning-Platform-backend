package com.smart.tutor.event;

/**
 * Feedback Stored Event (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Fires once {@code FeedbackHistoryService#record} has persisted a durable {@code
 * FeedbackHistory} row -- mirroring {@code InteractionStoredEvent}'s (Chapter 10D) and {@code
 * LessonStoredEvent}'s (Chapter 10C) own persistence-confirmation role. {@code historyRowId} is
 * the generated primary key of the just-written row, letting a listener correlate this event back
 * to the exact {@code FeedbackHistory} entity without a re-query. Expected call shape: {@code new
 * FeedbackStoredEvent(feedbackId, tutorSessionId, historyRowId)}.
 */
public record FeedbackStoredEvent(String feedbackId, String tutorSessionId, Long historyRowId) {
}
