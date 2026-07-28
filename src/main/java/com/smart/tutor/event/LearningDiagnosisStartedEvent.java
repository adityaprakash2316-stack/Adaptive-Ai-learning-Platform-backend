package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by LearningDiagnosisService right before
 * LearningDiagnosisEngine#diagnose runs -- the Chapter 9C counterpart
 * to ReasoningStartedEvent, marking the start, rather than the end, of
 * a pipeline step. Useful for a future dashboard wanting to measure
 * in-flight diagnosis calls without needing to correlate start/end
 * manually from LearningDiagnosisCompletedEvent alone.
 */
public record LearningDiagnosisStartedEvent(
        Long studentId,
        Long sessionId,
        String reasoningId,
        LocalDateTime occurredAt
) {
    public LearningDiagnosisStartedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
