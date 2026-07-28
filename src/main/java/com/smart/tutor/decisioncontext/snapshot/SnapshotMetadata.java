package com.smart.tutor.decisioncontext.snapshot;

import java.time.LocalDateTime;

/**
 * Snapshot Metadata (Chapter 9A production hardening -- Decision
 * Context Snapshot).
 *
 * The identity/bookkeeping half of a {@link DecisionContextSnapshot},
 * split out as its own value object (DTO Pattern) so a caller that only
 * needs "which snapshot, of which context, taken when" doesn't need to
 * pull the full snapshot payload (all six summary strings) off the
 * entity.
 */
public record SnapshotMetadata(String snapshotId, String contextId, Long studentId, Long sessionId,
                                LocalDateTime createdAt, String contextVersion) {

    public static SnapshotMetadata of(DecisionContextSnapshot snapshot) {
        return new SnapshotMetadata(snapshot.getSnapshotId(), snapshot.getContextId(), snapshot.getStudentId(),
                snapshot.getSessionId(), snapshot.getCreatedAt(), snapshot.getContextVersion());
    }
}
