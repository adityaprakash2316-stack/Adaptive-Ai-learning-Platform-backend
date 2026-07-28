package com.smart.tutor.event;
import java.time.LocalDateTime;
/**
 * Fired by StrategySelectionService right after
 * StrategySelectionEngine#select returns a StrategyResult successfully,
 * before it is stored -- the Chapter 9D counterpart to
 * LearningDiagnosisCompletedEvent. Carries the headline reading only
 * (not the full StrategyResult) so listeners that just want to react to
 * "a strategy was selected" don't need to depend on the strategy
 * package's result types.
 */
public record StrategySelectedEvent(
        String strategyId,
        Long studentId,
        Long sessionId,
        String selectedStrategy,
        double rankingScore,
        LocalDateTime occurredAt
) {
    public StrategySelectedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
