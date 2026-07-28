package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by LearningDiagnosisService right after
 * LearningDiagnosisEngine#diagnose returns a LearningDiagnosisResult
 * successfully, before it is stored -- the Chapter 9C counterpart to
 * ReasoningCompletedEvent. Carries the headline reading only (not the
 * full LearningDiagnosisResult) so listeners that just want to react to
 * "student diagnosis finished" don't need to depend on the diagnosis
 * package's result types.
 */
public record LearningDiagnosisCompletedEvent(
        String diagnosisId,
        Long studentId,
        Long sessionId,
        String learningStyle,
        double confidenceOverall,
        LocalDateTime occurredAt
) {
    public LearningDiagnosisCompletedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
