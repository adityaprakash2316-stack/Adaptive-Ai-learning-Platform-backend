package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by ReasoningService right before ReasoningEngine#reason runs --
 * the Chapter 9B counterpart to DecisionContextCreatedEvent marking the
 * start, rather than the end, of a pipeline step. Useful for a future
 * dashboard wanting to measure in-flight reasoning calls without
 * needing to correlate start/end manually from ReasoningCompletedEvent
 * alone.
 */
public record ReasoningStartedEvent(
        Long studentId,
        Long sessionId,
        String contextId,
        LocalDateTime occurredAt
) {
    public ReasoningStartedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
