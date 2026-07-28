package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by DecisionContextService whenever DecisionContextCache is
 * written to (a freshly built context being cached) or served from
 * (a cache hit avoiding a rebuild) -- {@code cacheHit} distinguishes
 * the two so a listener can track hit rate without polling
 * DecisionContextCache#stats() directly.
 */
public record DecisionContextCachedEvent(
        String contextId,
        Long studentId,
        Long sessionId,
        String cacheKey,
        boolean cacheHit,
        LocalDateTime occurredAt
) {
    public DecisionContextCachedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
