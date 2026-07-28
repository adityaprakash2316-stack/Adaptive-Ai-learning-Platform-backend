package com.smart.tutor.diagnosis;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.util.List;

/**
 * Diagnosis Validation Report (Chapter 9C production hardening --
 * Diagnosis Validator).
 *
 * The output of {@link LearningDiagnosisValidator#validate}, mirroring
 * {@code com.smart.tutor.decisioncontext.ValidationReport}'s own shape
 * exactly for the same reason: {@code valid} is true only when there
 * are no CRITICAL-severity findings. WARNING/INFO findings (e.g. "no
 * sessionId on this diagnosis") don't block a diagnosis from being
 * used, they just travel alongside it as visible caveats a caller --
 * Chapter 9D, an audit dashboard, a teacher view -- can choose to act
 * on or ignore.
 *
 * Reuses {@link DecisionReason} rather than inventing a near-duplicate
 * finding type, the same choice every other "reason" shape in this
 * codebase makes (see {@link LearningDiagnosisExplanation}'s own
 * javadoc).
 */
public record DiagnosisValidationReport(boolean valid, List<DecisionReason> findings) {

    public static DiagnosisValidationReport allClear() {
        return new DiagnosisValidationReport(true, List.of());
    }

    public List<DecisionReason> criticalFindings() {
        return findings.stream().filter(f -> f.severity() == DecisionReason.Severity.CRITICAL).toList();
    }

    public List<DecisionReason> warningFindings() {
        return findings.stream().filter(f -> f.severity() == DecisionReason.Severity.WARNING).toList();
    }
}
