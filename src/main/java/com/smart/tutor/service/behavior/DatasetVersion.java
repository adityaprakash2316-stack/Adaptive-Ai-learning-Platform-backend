package com.smart.tutor.service.behavior;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Dataset Version (Phase 2, Priority 4 support type).
 *
 * A dataset "version" here just means "when was this export produced,
 * against which feature schema" -- there is no versioned dataset table
 * to increment against, so the version tag is derived (timestamp +
 * schema version) rather than stored and incremented. Good enough to
 * answer "is Dataset V1 comparable to Dataset V2" per the roadmap
 * example (Model A -> Dataset V1, Model B -> Dataset V2): two exports
 * are comparable exactly when their {@code featureSchemaVersion} matches.
 */
public record DatasetVersion(String label, String featureSchemaVersion) {

    private static final DateTimeFormatter LABEL_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public static DatasetVersion generate(String featureSchemaVersion) {
        return new DatasetVersion(LocalDateTime.now().format(LABEL_FORMAT) + "-" + featureSchemaVersion, featureSchemaVersion);
    }
}
