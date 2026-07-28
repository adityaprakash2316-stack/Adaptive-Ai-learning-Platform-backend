package com.smart.tutor.data.governance;

import java.time.Instant;
import java.util.List;

public record GovernanceReport(
        String subjectId,
        boolean compliant,
        List<String> violations,
        Instant generatedAt) {

    public GovernanceReport {
        violations = violations == null ? List.of() : List.copyOf(violations);
    }
}
