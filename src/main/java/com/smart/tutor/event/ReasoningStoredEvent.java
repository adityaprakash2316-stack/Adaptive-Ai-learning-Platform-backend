package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by ReasoningService right after a ReasoningResult is persisted
 * to Reasoning History -- the Chapter 9B counterpart to
 * DecisionContextCachedEvent, marking "this result is now durably
 * retrievable via GET /api/v1/reasoning/history/{studentId}", distinct
 * from ReasoningCompletedEvent which only means "the computation
 * finished."
 */
public record ReasoningStoredEvent(
        Long historyId,
        String reasoningId,
        Long studentId,
        Long sessionId,
        LocalDateTime occurredAt
) {
    public ReasoningStoredEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
