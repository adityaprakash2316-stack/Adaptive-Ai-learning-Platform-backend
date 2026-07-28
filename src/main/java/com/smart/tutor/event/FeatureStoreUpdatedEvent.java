package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by FeatureExtractorService after a batch extraction finishes (e.g.
 * "produce feature vectors for every behavior row belonging to student X",
 * or a platform-wide export). {@code studentId} is null for a platform-wide
 * batch, matching the same convention DatasetExportedEvent uses for scope.
 *
 * There is deliberately no persistent FeatureStore table yet -- vectors are
 * computed on demand and streamed out (CSV / in-memory list) rather than
 * stored, so this event signals "a batch was produced", not "a table row
 * was written". A future Phase 3 FeatureStore can start listening to this
 * event without anything upstream changing.
 */
public record FeatureStoreUpdatedEvent(
        Long studentId,
        int vectorCount,
        LocalDateTime occurredAt
) {
    public FeatureStoreUpdatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
