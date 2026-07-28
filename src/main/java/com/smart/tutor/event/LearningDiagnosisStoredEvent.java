package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by LearningDiagnosisService right after a LearningDiagnosisResult
 * is persisted to Learning Diagnosis History -- the Chapter 9C
 * counterpart to ReasoningStoredEvent, marking "this diagnosis is now
 * durably retrievable via GET /api/v1/diagnosis/history/{studentId}",
 * distinct from LearningDiagnosisCompletedEvent which only means "the
 * computation finished."
 */
public record LearningDiagnosisStoredEvent(
        Long historyId,
        String diagnosisId,
        Long studentId,
        Long sessionId,
        LocalDateTime occurredAt
) {
    public LearningDiagnosisStoredEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
