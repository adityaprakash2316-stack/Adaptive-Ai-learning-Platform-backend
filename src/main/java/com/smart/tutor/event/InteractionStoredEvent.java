package com.smart.tutor.event;

/**
 * Interaction Stored Event (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Fires once {@code InteractionHistoryService#record} has persisted a durable {@code
 * InteractionHistory} row -- mirroring {@code LessonStoredEvent}'s (Chapter 10C) and {@code
 * ConversationCompletedEvent}'s own persistence-confirmation role. {@code historyRowId} is the
 * generated primary key of the just-written row, letting a listener correlate this event back to
 * the exact {@code InteractionHistory} entity without a re-query. Expected call shape: {@code new
 * InteractionStoredEvent(interactionId, tutorSessionId, historyRowId)}.
 */
public record InteractionStoredEvent(String interactionId, String tutorSessionId, Long historyRowId) {
}
