package com.smart.tutor.data.metadata;

import java.time.Instant;
import java.util.List;

public record DataValidationReport(
        String subjectId,
        boolean valid,
        List<String> findings,
        Instant generatedAt) {

    public DataValidationReport {
        findings = findings == null ? List.of() : List.copyOf(findings);
    }
}
