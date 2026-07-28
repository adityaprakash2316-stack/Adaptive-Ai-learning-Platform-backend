package com.smart.tutor.service.feature;

import java.time.LocalDateTime;

/**
 * Feature Snapshot (Phase 2, Priority 1 support type).
 *
 * Captures the metadata of one FeatureStoreService batch write (or
 * export): when it happened, which schema version was used, and how
 * many vectors / how many failed validation. Deliberately NOT a JPA
 * entity -- persisting every batch's metadata forever isn't needed the
 * way the vectors themselves are; a snapshot is a return value used
 * within {@code DatasetMetadata} to describe one export/save operation,
 * not a queryable history table.
 */
public record FeatureSnapshot(
        LocalDateTime timestamp,
        String featureVersion,
        int vectorCount,
        int lowQualityCount,
        double averageQualityScore
) {
}
