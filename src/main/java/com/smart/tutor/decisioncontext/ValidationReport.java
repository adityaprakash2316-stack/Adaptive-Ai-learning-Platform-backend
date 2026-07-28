package com.smart.tutor.decisioncontext;

import java.util.List;

/**
 * Validation Report (Chapter 9A).
 *
 * The chapter brief's "Generate Validation Report" output of {@link
 * DecisionValidator}. {@code valid} is true only when there are no
 * CRITICAL-severity findings -- WARNING/INFO findings (e.g. "no memory
 * yet for a brand-new student") don't block a context from being handed
 * to Chapter 9B, they just travel alongside it as visible caveats.
 */
public record ValidationReport(boolean valid, List<DecisionReason> findings) {

    public static ValidationReport allClear() {
        return new ValidationReport(true, List.of());
    }

    public List<DecisionReason> criticalFindings() {
        return findings.stream().filter(f -> f.severity() == DecisionReason.Severity.CRITICAL).toList();
    }
}
