package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by DecisionContextService right after Builder -&gt; Assembler -&gt;
 * Factory produce a fresh DecisionContext (cache miss). Never fired on
 * a cache hit -- see DecisionContextCachedEvent for that case.
 */
public record DecisionContextCreatedEvent(
        String contextId,
        Long studentId,
        Long sessionId,
        LocalDateTime occurredAt
) {
    public DecisionContextCreatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
