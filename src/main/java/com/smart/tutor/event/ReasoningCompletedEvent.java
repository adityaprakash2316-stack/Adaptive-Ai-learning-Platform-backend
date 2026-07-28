package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by ReasoningService right after ReasoningEngine#reason returns
 * a ReasoningResult successfully, before it is stored -- the Chapter 9B
 * counterpart to DecisionContextCreatedEvent. Carries the headline
 * reading only (not the full ReasoningResult) so listeners that just
 * want to react to "student reasoning finished" don't need to depend on
 * the reasoning package's result types.
 */
public record ReasoningCompletedEvent(
        String reasoningId,
        Long studentId,
        Long sessionId,
        String currentLearningState,
        double confidenceOverall,
        LocalDateTime occurredAt
) {
    public ReasoningCompletedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
