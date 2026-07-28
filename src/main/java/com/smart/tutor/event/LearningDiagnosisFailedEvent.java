package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by LearningDiagnosisService when LearningDiagnosisEngine#diagnose
 * (or the subsequent history/audit persistence) throws -- the Chapter
 * 9C counterpart to ReasoningFailedEvent. Carries just enough to
 * correlate the failure back to a student/session/reasoningId without
 * re-throwing exception internals through the event bus; the original
 * exception is still propagated to the caller by LearningDiagnosisService
 * itself (see its javadoc).
 */
public record LearningDiagnosisFailedEvent(
        Long studentId,
        Long sessionId,
        String reasoningId,
        String reason,
        LocalDateTime occurredAt
) {
    public LearningDiagnosisFailedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
