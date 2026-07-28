package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by ReasoningService when ReasoningEngine#reason (or the
 * subsequent history/audit persistence) throws -- the one event in this
 * chapter's set that does NOT have a Chapter 9A analogue, since Chapter
 * 9A's pipeline has no single "the whole thing failed" signal of its
 * own. Carries just enough to correlate the failure back to a student/
 * session/context without re-throwing exception internals through the
 * event bus; the original exception is still propagated to the caller
 * by ReasoningService itself (see its javadoc).
 */
public record ReasoningFailedEvent(
        Long studentId,
        Long sessionId,
        String contextId,
        String reason,
        LocalDateTime occurredAt
) {
    public ReasoningFailedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
