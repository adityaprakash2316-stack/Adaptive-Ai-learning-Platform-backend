package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired by DatasetExportService immediately after an export, reporting how
 * many of the exported rows are "thin" -- missing every outcome signal
 * (quizScore, verificationScore, and transferQuestionScore all null) and
 * therefore low-value for future training. This is a lightweight
 * completeness check, not a re-run of BehaviorValidator (every persisted
 * row already passed that at write time); it exists so a dataset consumer
 * can be warned about signal sparsity without re-scanning the export
 * itself.
 */
public record DatasetValidatedEvent(
        String scope,
        Long studentId,
        int rowCount,
        int thinRowCount,
        LocalDateTime occurredAt
) {
    public DatasetValidatedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
