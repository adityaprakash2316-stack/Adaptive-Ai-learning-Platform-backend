package com.smart.tutor.service.behavior;

import java.time.LocalDateTime;

/**
 * Dataset Metadata (Phase 2, Priority 4).
 *
 * "Every exported dataset should have metadata" -- this is that record.
 * Built by DatasetExportService at export time and returned alongside
 * (not instead of) the CSV, via the {@code /dataset/metadata*} endpoints.
 * Not persisted as its own table: an export is a point-in-time snapshot
 * of whatever's currently in student_behaviors, so a metadata row here
 * would go stale the instant new behavior rows are logged. If a future
 * phase needs an audit trail of past exports, this is the shape to
 * persist -- deliberately kept as a simple record until that's needed.
 */
public record DatasetMetadata(
        String scope, // ALL or STUDENT, matches DatasetExportedEvent's convention
        Long studentId, // null for ALL scope
        DatasetVersion version,
        LocalDateTime createdAt,
        int recordCount,
        int featureCount,
        String schemaVersion,
        double qualityScore, // average across the batch
        String exportedBy, // caller identity; "system" until auth/user context exists
        DatasetStatistics statistics
) {
}
