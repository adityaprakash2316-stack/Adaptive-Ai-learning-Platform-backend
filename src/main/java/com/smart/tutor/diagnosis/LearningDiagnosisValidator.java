package com.smart.tutor.diagnosis;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Learning Diagnosis Validator (Chapter 9C production hardening --
 * Diagnosis Validator).
 *
 * Optional production-polish sibling to the core extract-analyze-assemble
 * pipeline ({@link LearningDiagnosisEngine}), mirroring the role
 * {@code com.smart.tutor.decisioncontext.DecisionValidator} and {@code
 * com.smart.tutor.decisioncontext.health.ContextHealthService} play for
 * Chapter 9A: it never repairs, rejects, or re-derives a {@link
 * LearningDiagnosisResult} -- it only reports on one that already
 * exists. A diagnosis with CRITICAL findings is still handed back to
 * the caller as-is, just marked invalid, so the caller (a future
 * Chapter 9D, an audit job, a teacher dashboard) decides what "invalid"
 * means for it.
 *
 * <p>Three responsibilities, matching the chapter brief exactly:
 * <ol>
 *   <li><b>Verify diagnosis completeness</b> -- every field {@link
 *   LearningDiagnosisFactory} is expected to always populate is checked
 *   for presence. In normal operation this never fires (the factory is
 *   the only writer and always populates every field), but {@link
 *   #validate} is written to accept any {@code LearningDiagnosisResult}
 *   reaching it -- including one reconstructed from persisted history
 *   for a re-audit pass, or handed in during a future integration --
 *   not only ones fresh off the factory, the same defensive posture
 *   {@code DecisionValidator} takes toward a {@code DecisionContext} it
 *   didn't build itself.</li>
 *   <li><b>Validate confidence</b> -- {@link LearningDiagnosisConfidence}'s
 *   three components must fall inside [0,1], and an unreliable overall
 *   confidence (below {@link LearningDiagnosisConfidence#RELIABLE_THRESHOLD})
 *   is surfaced as a visible warning rather than silently accepted.</li>
 *   <li><b>Detect inconsistent diagnosis</b> -- cross-checks between
 *   classifications that should not normally contradict each other
 *   (e.g. a STRONG learning foundation paired with LOW knowledge
 *   readiness), plus a confidence/explanation cross-check (a diagnosis
 *   marked reliable should not simultaneously carry a CRITICAL
 *   explanation finding).</li>
 * </ol>
 *
 * Pure and side-effect-free -- same input always produces the same
 * output, no I/O, no mutation, safe to call concurrently.
 */
@Component
public class LearningDiagnosisValidator {

    private static final double W_COMPLETENESS = 0.4;
    private static final double W_CONFIDENCE = 0.3;
    private static final double W_CONSISTENCY = 0.3;

    private static final String MISSING_PREFIX = "DIAGNOSIS_MISSING_";
    private static final String CONFIDENCE_PREFIX = "DIAGNOSIS_CONFIDENCE_";
    private static final String LOW_CONFIDENCE_CODE = "DIAGNOSIS_LOW_CONFIDENCE";
    private static final String INCONSISTENT_PREFIX = "DIAGNOSIS_INCONSISTENT_";

    /** Runs all three checks and returns the full findings list plus a valid/invalid verdict.
     * {@code valid} is true only when no CRITICAL finding was raised. */
    public DiagnosisValidationReport validate(LearningDiagnosisResult result) {
        List<DecisionReason> findings = new ArrayList<>();

        if (result == null) {
            findings.add(DecisionReason.critical("DIAGNOSIS_NULL_RESULT", "No LearningDiagnosisResult was supplied to validate."));
            return new DiagnosisValidationReport(false, List.copyOf(findings));
        }

        checkCompleteness(result, findings);
        checkConfidence(result, findings);
        checkConsistency(result, findings);

        boolean valid = findings.stream().noneMatch(f -> f.severity() == DecisionReason.Severity.CRITICAL);
        return new DiagnosisValidationReport(valid, List.copyOf(findings));
    }

    /** Re-expresses {@link #validate}'s findings as a 0.0-1.0 health score per responsibility
     * (completeness / confidence / consistency), plus a weighted overall. Weights: completeness
     * carries the most (0.4) since a diagnosis missing core fields is unusable regardless of how
     * confident or internally consistent the fields that ARE present look; confidence and
     * consistency are weighted equally (0.3 each) below that -- a low-confidence-but-consistent
     * diagnosis and a high-confidence-but-self-contradicting one are both real problems, neither
     * more severe than the other in general. */
    public DiagnosisHealth health(LearningDiagnosisResult result) {
        DiagnosisValidationReport report = validate(result);

        double completenessScore = scoreCategory(report, MISSING_PREFIX);
        // A missing confidence/profile isn't just an overall completeness problem -- it also
        // means confidence couldn't be validated at all and consistency couldn't be checked at
        // all, so those specific MISSING_ findings fold into their own bucket too rather than
        // letting an entirely-empty result score a misleadingly perfect 1.0 on confidence and
        // consistency just because there was nothing there to flag as low or inconsistent.
        double confidenceScore = scoreCategory(report, CONFIDENCE_PREFIX, LOW_CONFIDENCE_CODE, MISSING_PREFIX + "CONFIDENCE");
        double consistencyScore = scoreCategory(report, INCONSISTENT_PREFIX, MISSING_PREFIX + "PROFILE");

        double overall = W_COMPLETENESS * completenessScore + W_CONFIDENCE * confidenceScore
                + W_CONSISTENCY * consistencyScore;

        return new DiagnosisHealth(round(overall), round(completenessScore), round(confidenceScore), round(consistencyScore));
    }

    /** "Verify diagnosis completeness" -- every field LearningDiagnosisFactory always populates
     * is checked. sessionId is deliberately excluded: a diagnosis can legitimately describe a
     * student's condition outside of any one session, so a null sessionId is not itself a
     * completeness problem. */
    private void checkCompleteness(LearningDiagnosisResult result, List<DecisionReason> findings) {
        requirePresent(result.diagnosisId(), "diagnosisId", true, findings);
        requirePresent(result.studentId(), "studentId", true, findings);
        requirePresent(result.reasoningId(), "reasoningId", false, findings);
        requirePresent(result.confidence(), "confidence", true, findings);
        requirePresent(result.learningStyle(), "learningStyle", false, findings);
        requirePresent(result.knowledgeReadiness(), "knowledgeReadiness", false, findings);
        requirePresent(result.learningFoundation(), "learningFoundation", false, findings);
        requirePresent(result.retentionStatus(), "retentionStatus", false, findings);
        requirePresent(result.reasoningAbility(), "reasoningAbility", false, findings);
        requirePresent(result.learningStability(), "learningStability", false, findings);
        requirePresent(result.learningMomentum(), "learningMomentum", false, findings);
        requirePresent(result.motivation(), "motivation", false, findings);
        requirePresent(result.cognitiveLoad(), "cognitiveLoad", false, findings);
        requirePresent(result.teacherSummary(), "teacherSummary", false, findings);
        requirePresent(result.diagnosisExplanation(), "diagnosisExplanation", false, findings);
        requirePresent(result.profile(), "profile", true, findings);
        requirePresent(result.timestamp(), "timestamp", false, findings);
    }

    private void requirePresent(Object value, String fieldName, boolean critical, List<DecisionReason> findings) {
        if (value != null) return;
        String code = MISSING_PREFIX + fieldName.toUpperCase();
        String message = "LearningDiagnosisResult#" + fieldName + "() is null.";
        findings.add(critical ? DecisionReason.critical(code, message) : DecisionReason.warning(code, message));
    }

    /** "Validate confidence" -- range-checks LearningDiagnosisConfidence's three components and
     * flags an unreliable overall confidence as a visible warning rather than letting it pass
     * through silently. */
    private void checkConfidence(LearningDiagnosisResult result, List<DecisionReason> findings) {
        LearningDiagnosisConfidence confidence = result.confidence();
        if (confidence == null) return; // already flagged by checkCompleteness

        checkUnitRange(confidence.overall(), "overall", findings);
        checkUnitRange(confidence.sourceReliability(), "sourceReliability", findings);
        checkUnitRange(confidence.classificationConsistency(), "classificationConsistency", findings);

        if (!confidence.isReliable()) {
            findings.add(DecisionReason.warning(LOW_CONFIDENCE_CODE,
                    "Diagnosis confidence " + confidence.overall() + " is below the reliable threshold "
                            + LearningDiagnosisConfidence.RELIABLE_THRESHOLD + "."));
        }
    }

    private void checkUnitRange(double value, String fieldName, List<DecisionReason> findings) {
        if (value < 0.0 || value > 1.0) {
            findings.add(DecisionReason.critical(CONFIDENCE_PREFIX + fieldName.toUpperCase() + "_OUT_OF_RANGE",
                    "LearningDiagnosisConfidence#" + fieldName + "() = " + value + " is outside the valid [0,1] range."));
        }
    }

    /** "Detect inconsistent diagnosis" -- cross-checks between classifications that, taken
     * together, should not normally contradict each other. Every finding here is WARNING, not
     * CRITICAL: an unusual combination is worth surfacing for review, but on its own it is not
     * proof the diagnosis is wrong -- a genuinely unusual student profile is possible. */
    private void checkConsistency(LearningDiagnosisResult result, List<DecisionReason> findings) {
        checkFoundationVsReadiness(result, findings);
        checkRetentionVsFoundation(result, findings);
        checkReliableButCritical(result, findings);
    }

    private void checkFoundationVsReadiness(LearningDiagnosisResult result, List<DecisionReason> findings) {
        LearningDiagnosisProfile.LearningFoundation foundation = result.learningFoundation();
        LearningDiagnosisProfile.KnowledgeReadinessLevel readiness = result.knowledgeReadiness();
        if (foundation == null || readiness == null) return;

        if (foundation == LearningDiagnosisProfile.LearningFoundation.STRONG
                && readiness == LearningDiagnosisProfile.KnowledgeReadinessLevel.LOW) {
            findings.add(DecisionReason.warning(INCONSISTENT_PREFIX + "FOUNDATION_READINESS",
                    "Learning foundation is STRONG but knowledge readiness is LOW -- an unusual combination worth reviewing."));
        } else if (foundation == LearningDiagnosisProfile.LearningFoundation.WEAK
                && readiness == LearningDiagnosisProfile.KnowledgeReadinessLevel.HIGH) {
            findings.add(DecisionReason.warning(INCONSISTENT_PREFIX + "FOUNDATION_READINESS",
                    "Learning foundation is WEAK but knowledge readiness is HIGH -- an unusual combination worth reviewing."));
        }
    }

    private void checkRetentionVsFoundation(LearningDiagnosisResult result, List<DecisionReason> findings) {
        LearningDiagnosisProfile.RetentionStatus retention = result.retentionStatus();
        LearningDiagnosisProfile.LearningFoundation foundation = result.learningFoundation();
        if (retention == null || foundation == null) return;

        if (retention == LearningDiagnosisProfile.RetentionStatus.EXCELLENT
                && foundation == LearningDiagnosisProfile.LearningFoundation.WEAK) {
            findings.add(DecisionReason.warning(INCONSISTENT_PREFIX + "RETENTION_FOUNDATION",
                    "Retention is EXCELLENT but learning foundation is WEAK -- an unusual combination worth reviewing."));
        }
    }

    /** A diagnosis whose own confidence reads as reliable should not, at the same time, carry a
     * CRITICAL explanation finding (e.g. DIAGNOSIS_WEAK_FOUNDATION_DECLINING) -- that pairing
     * means the confidence score and the explanation trail disagree about how much attention
     * this diagnosis needs. */
    private void checkReliableButCritical(LearningDiagnosisResult result, List<DecisionReason> findings) {
        LearningDiagnosisConfidence confidence = result.confidence();
        LearningDiagnosisExplanation explanation = result.diagnosisExplanation();
        if (confidence == null || explanation == null) return;

        boolean hasCritical = explanation.findings().stream()
                .anyMatch(f -> f.severity() == DecisionReason.Severity.CRITICAL);
        if (confidence.isReliable() && hasCritical) {
            findings.add(DecisionReason.warning(INCONSISTENT_PREFIX + "CONFIDENT_BUT_CRITICAL_FINDINGS",
                    "Diagnosis confidence is reliable but the diagnosis explanation contains a CRITICAL finding -- review before acting on this diagnosis."));
        }
    }

    /** 1.0 minus a penalty per finding whose code falls in the given category (matched by
     * prefix and/or exact code): 0.34 per CRITICAL, 0.10 per WARNING, floored at 0.0 -- same
     * penalty curve {@code ContextHealthService#integrityScore} uses, so a single critical
     * problem in a category dominates that category's score the same way it dominates
     * DecisionValidator's overall valid/invalid verdict. */
    private double scoreCategory(DiagnosisValidationReport report, String... codeMatchers) {
        double penalty = 0.0;
        for (DecisionReason finding : report.findings()) {
            boolean matches = false;
            for (String matcher : codeMatchers) {
                if (finding.code().startsWith(matcher) || finding.code().equals(matcher)) {
                    matches = true;
                    break;
                }
            }
            if (!matches) continue;
            penalty += finding.severity() == DecisionReason.Severity.CRITICAL ? 0.34 : 0.10;
        }
        return Math.max(0.0, 1.0 - penalty);
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
