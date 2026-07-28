package com.smart.tutor.event;
import java.time.LocalDateTime;
/**
 * Fired by StrategySelectionService right after a StrategyResult is
 * persisted to Strategy History -- the Chapter 9D counterpart to
 * LearningDiagnosisStoredEvent, marking "this selection is now durably
 * retrievable via GET /api/v1/strategy/history/{studentId}," distinct
 * from StrategySelectedEvent which only means "the computation
 * finished."
 */
public record StrategyStoredEvent(
        Long historyId,
        String strategyId,
        Long studentId,
        Long sessionId,
        LocalDateTime occurredAt
) {
    public StrategyStoredEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
