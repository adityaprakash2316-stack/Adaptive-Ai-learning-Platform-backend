package com.smart.tutor.event;
import java.time.LocalDateTime;
/**
 * Fired by StrategySelectionService right before
 * StrategySelectionEngine#select runs -- the Chapter 9D counterpart to
 * LearningDiagnosisStartedEvent, marking the start of a strategy
 * selection pass.
 */
public record StrategySelectionStartedEvent(
        Long studentId,
        Long sessionId,
        String diagnosisId,
        LocalDateTime occurredAt
) {
    public StrategySelectionStartedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
