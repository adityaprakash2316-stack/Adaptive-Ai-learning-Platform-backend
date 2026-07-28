package com.smart.tutor.event;

import java.time.LocalDateTime;

/** Fired after ReportService finishes assembling a progress report for a student. */
public record ReportGeneratedEvent(
        Long studentId,
        String periodType, // WEEKLY, MONTHLY
        double overallMasteryPercent,
        LocalDateTime occurredAt
) {
    public ReportGeneratedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
