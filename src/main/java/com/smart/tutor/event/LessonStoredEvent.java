package com.smart.tutor.event;

/**
 * Lesson Stored Event (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Fires once a delivered lesson has been persisted as a {@code LessonHistory} row by {@code
 * LessonHistoryService#record} -- distinct from {@link LessonRenderedEvent}, which fires on the
 * in-memory delivery itself, the same "rendered" vs. "stored" split {@code
 * ConversationMessageGeneratedEvent} and a durable-write event would draw if Chapter 10B named
 * one explicitly. Expected call shape: {@code new LessonStoredEvent(history.getLessonId(),
 * tutorSessionId, history.getId())}.
 */
public record LessonStoredEvent(String lessonId, String tutorSessionId, Long historyRowId) {
}
