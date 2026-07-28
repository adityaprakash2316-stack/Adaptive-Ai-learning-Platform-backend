package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by DatasetExportService whenever a CSV export (raw behavior rows
 * or normalized feature vectors) is produced. {@code scope} is "ALL" for
 * a platform-wide export or "STUDENT" for a single student's export, with
 * {@code studentId} null in the "ALL" case.
 */
public record DatasetExportedEvent(
        String scope,
        Long studentId,
        int rowCount,
        String format, // "RAW_CSV" or "FEATURE_CSV"
        LocalDateTime occurredAt
) {
    public DatasetExportedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
