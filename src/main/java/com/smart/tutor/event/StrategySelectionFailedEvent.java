package com.smart.tutor.event;
import java.time.LocalDateTime;
/**
 * Fired by StrategySelectionService when StrategySelectionEngine#select
 * (or the subsequent history/audit persistence) throws -- the Chapter
 * 9D counterpart to LearningDiagnosisFailedEvent. Carries just enough to
 * correlate the failure back to a student/session/diagnosisId without
 * re-throwing exception internals through the event bus; the original
 * exception is still propagated to the caller by StrategySelectionService
 * itself (see its javadoc).
 */
public record StrategySelectionFailedEvent(
        Long studentId,
        Long sessionId,
        String diagnosisId,
        String reason,
        LocalDateTime occurredAt
) {
    public StrategySelectionFailedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
