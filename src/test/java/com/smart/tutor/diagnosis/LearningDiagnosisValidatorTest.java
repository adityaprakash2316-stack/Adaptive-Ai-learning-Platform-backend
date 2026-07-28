package com.smart.tutor.diagnosis;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Learning Diagnosis Validator tests (Chapter 9C production hardening).
 *
 * Covers all three of {@link LearningDiagnosisValidator}'s stated
 * responsibilities -- completeness, confidence, and inconsistency
 * detection -- plus {@link LearningDiagnosisValidator#health}'s
 * numeric scoring derived from those same findings.
 */
class LearningDiagnosisValidatorTest {

    private final LearningDiagnosisValidator validator = new LearningDiagnosisValidator();
    private final LearningDiagnosisAnalyzer analyzer = new LearningDiagnosisAnalyzer();
    private final LearningDiagnosisFactory factory = new LearningDiagnosisFactory();

    private LearningDiagnosisContext realisticContext(double overallConfidenceInput, boolean reliable) {
        return new LearningDiagnosisContext("reasoning-val-1", 1L, 2L, "ctx-1",
                com.smart.tutor.reasoning.ReasoningProfile.LearningState.STABLE, 0.6, 0.6, 0.6, 0.6, 0.6, 0.6,
                0.6, 0.6, 0.6, 0.6, com.smart.tutor.reasoning.ReasoningProfile.MemoryStatus.MODERATE, 0.5,
                overallConfidenceInput, reliable, LocalDateTime.now());
    }

    private LearningDiagnosisResult realisticResult() {
        LearningDiagnosisContext dc = realisticContext(0.8, true);
        LearningDiagnosisProfile profile = analyzer.analyze(dc);
        return factory.build(dc, profile);
    }

    private LearningDiagnosisResult withOverrides(LearningDiagnosisResult base,
                                                    LearningDiagnosisConfidence confidence,
                                                    LearningDiagnosisProfile.LearningFoundation foundation,
                                                    LearningDiagnosisProfile.KnowledgeReadinessLevel readiness,
                                                    LearningDiagnosisProfile.RetentionStatus retention) {
        return new LearningDiagnosisResult(base.diagnosisId(), base.studentId(), base.sessionId(), base.reasoningId(),
                confidence != null ? confidence : base.confidence(), base.learningStyle(),
                readiness != null ? readiness : base.knowledgeReadiness(),
                foundation != null ? foundation : base.learningFoundation(),
                retention != null ? retention : base.retentionStatus(),
                base.reasoningAbility(), base.learningStability(), base.learningMomentum(), base.motivation(),
                base.cognitiveLoad(), base.teacherSummary(), base.diagnosisExplanation(), base.profile(), base.timestamp());
    }

    // ---------- Completeness ----------

    @Test
    void validateOnNullResultIsInvalidWithCriticalFinding() {
        DiagnosisValidationReport report = validator.validate(null);

        assertFalse(report.valid());
        assertEquals(1, report.criticalFindings().size());
        assertEquals("DIAGNOSIS_NULL_RESULT", report.criticalFindings().get(0).code());
    }

    @Test
    void validateOnFullyPopulatedFactoryOutputIsValidWithNoMissingFieldFindings() {
        LearningDiagnosisResult result = realisticResult();

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream().noneMatch(f -> f.code().startsWith("DIAGNOSIS_MISSING_")));
    }

    @Test
    void validateFlagsMissingDiagnosisIdAsCritical() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult withNullId = new LearningDiagnosisResult(null, base.studentId(), base.sessionId(),
                base.reasoningId(), base.confidence(), base.learningStyle(), base.knowledgeReadiness(),
                base.learningFoundation(), base.retentionStatus(), base.reasoningAbility(), base.learningStability(),
                base.learningMomentum(), base.motivation(), base.cognitiveLoad(), base.teacherSummary(),
                base.diagnosisExplanation(), base.profile(), base.timestamp());

        DiagnosisValidationReport report = validator.validate(withNullId);

        assertFalse(report.valid());
        assertTrue(report.criticalFindings().stream().anyMatch(f -> f.code().equals("DIAGNOSIS_MISSING_DIAGNOSISID")));
    }

    @Test
    void validateFlagsMissingConfidenceAsCriticalAndSkipsDownstreamConfidenceChecks() {
        LearningDiagnosisResult base = realisticResult();
        // withOverrides falls back to base when null is passed, so confidence is nulled out via
        // a fresh record directly instead.
        LearningDiagnosisResult result = new LearningDiagnosisResult(base.diagnosisId(), base.studentId(),
                base.sessionId(), base.reasoningId(), null, base.learningStyle(), base.knowledgeReadiness(),
                base.learningFoundation(), base.retentionStatus(), base.reasoningAbility(), base.learningStability(),
                base.learningMomentum(), base.motivation(), base.cognitiveLoad(), base.teacherSummary(),
                base.diagnosisExplanation(), base.profile(), base.timestamp());

        DiagnosisValidationReport report = validator.validate(result);

        assertFalse(report.valid());
        assertTrue(report.criticalFindings().stream().anyMatch(f -> f.code().equals("DIAGNOSIS_MISSING_CONFIDENCE")));
        assertTrue(report.findings().stream().noneMatch(f -> f.code().startsWith("DIAGNOSIS_CONFIDENCE_")));
        assertTrue(report.findings().stream().noneMatch(f -> f.code().equals("DIAGNOSIS_LOW_CONFIDENCE")));
    }

    @Test
    void validateFlagsMissingSessionIdAsNothingSinceItsOptional() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult withNullSession = new LearningDiagnosisResult(base.diagnosisId(), base.studentId(),
                null, base.reasoningId(), base.confidence(), base.learningStyle(), base.knowledgeReadiness(),
                base.learningFoundation(), base.retentionStatus(), base.reasoningAbility(), base.learningStability(),
                base.learningMomentum(), base.motivation(), base.cognitiveLoad(), base.teacherSummary(),
                base.diagnosisExplanation(), base.profile(), base.timestamp());

        DiagnosisValidationReport report = validator.validate(withNullSession);

        assertTrue(report.findings().stream().noneMatch(f -> f.code().contains("SESSIONID")));
    }

    // ---------- Confidence ----------

    @Test
    void validateFlagsOutOfRangeConfidenceAsCritical() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisConfidence badConfidence = new LearningDiagnosisConfidence(1.5, 0.8, 0.7);
        LearningDiagnosisResult result = withOverrides(base, badConfidence, null, null, null);

        DiagnosisValidationReport report = validator.validate(result);

        assertFalse(report.valid());
        assertTrue(report.criticalFindings().stream().anyMatch(f -> f.code().equals("DIAGNOSIS_CONFIDENCE_OVERALL_OUT_OF_RANGE")));
    }

    @Test
    void validateFlagsLowConfidenceAsWarningNotCritical() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisConfidence lowConfidence = new LearningDiagnosisConfidence(0.2, 0.3, 0.3);
        LearningDiagnosisResult result = withOverrides(base, lowConfidence, null, null, null);

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream()
                .anyMatch(f -> f.code().equals("DIAGNOSIS_LOW_CONFIDENCE") && f.severity() == DecisionReason.Severity.WARNING));
    }

    @Test
    void validateDoesNotFlagLowConfidenceWhenConfidenceIsReliable() {
        LearningDiagnosisResult result = realisticResult();
        assertTrue(result.confidence().isReliable());

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream().noneMatch(f -> f.code().equals("DIAGNOSIS_LOW_CONFIDENCE")));
    }

    // ---------- Inconsistency ----------

    @Test
    void validateFlagsStrongFoundationWithLowReadinessAsInconsistent() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult result = withOverrides(base, null,
                LearningDiagnosisProfile.LearningFoundation.STRONG,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.LOW, null);

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream().anyMatch(f -> f.code().equals("DIAGNOSIS_INCONSISTENT_FOUNDATION_READINESS")));
        assertTrue(report.valid()); // WARNING only, still valid
    }

    @Test
    void validateFlagsWeakFoundationWithHighReadinessAsInconsistent() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult result = withOverrides(base, null,
                LearningDiagnosisProfile.LearningFoundation.WEAK,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.HIGH, null);

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream().anyMatch(f -> f.code().equals("DIAGNOSIS_INCONSISTENT_FOUNDATION_READINESS")));
    }

    @Test
    void validateDoesNotFlagModerateFoundationWithMediumReadinessAsInconsistent() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult result = withOverrides(base, null,
                LearningDiagnosisProfile.LearningFoundation.MODERATE,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.MEDIUM, null);

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream().noneMatch(f -> f.code().startsWith("DIAGNOSIS_INCONSISTENT_")));
    }

    @Test
    void validateFlagsExcellentRetentionWithWeakFoundationAsInconsistent() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult result = withOverrides(base, null,
                LearningDiagnosisProfile.LearningFoundation.WEAK, null,
                LearningDiagnosisProfile.RetentionStatus.EXCELLENT);

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream().anyMatch(f -> f.code().equals("DIAGNOSIS_INCONSISTENT_RETENTION_FOUNDATION")));
    }

    @Test
    void validateFlagsReliableConfidenceWithCriticalExplanationFindingAsInconsistent() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisExplanation criticalExplanation = LearningDiagnosisExplanation.of(
                List.of(DecisionReason.critical("SOME_CRITICAL_CODE", "something critical")));
        LearningDiagnosisResult result = new LearningDiagnosisResult(base.diagnosisId(), base.studentId(),
                base.sessionId(), base.reasoningId(), base.confidence(), base.learningStyle(),
                base.knowledgeReadiness(), base.learningFoundation(), base.retentionStatus(),
                base.reasoningAbility(), base.learningStability(), base.learningMomentum(), base.motivation(),
                base.cognitiveLoad(), base.teacherSummary(), criticalExplanation, base.profile(), base.timestamp());
        assertTrue(result.confidence().isReliable());

        DiagnosisValidationReport report = validator.validate(result);

        assertTrue(report.findings().stream().anyMatch(f -> f.code().equals("DIAGNOSIS_INCONSISTENT_CONFIDENT_BUT_CRITICAL_FINDINGS")));
    }

    // ---------- Health scoring ----------

    @Test
    void healthOnCleanResultIsPerfectAndHealthy() {
        LearningDiagnosisResult result = realisticResult();

        DiagnosisHealth health = validator.health(result);

        assertEquals(1.0, health.completeness(), 1e-9);
        assertEquals(1.0, health.confidence(), 1e-9);
        assertEquals(1.0, health.consistency(), 1e-9);
        assertEquals(1.0, health.overall(), 1e-9);
        assertTrue(health.isHealthy());
    }

    @Test
    void healthPenalizesMissingCriticalFieldHeavilyInCompletenessBucketOnly() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult withNullId = new LearningDiagnosisResult(null, base.studentId(), base.sessionId(),
                base.reasoningId(), base.confidence(), base.learningStyle(), base.knowledgeReadiness(),
                base.learningFoundation(), base.retentionStatus(), base.reasoningAbility(), base.learningStability(),
                base.learningMomentum(), base.motivation(), base.cognitiveLoad(), base.teacherSummary(),
                base.diagnosisExplanation(), base.profile(), base.timestamp());

        DiagnosisHealth health = validator.health(withNullId);

        assertTrue(health.completeness() < 1.0);
        assertEquals(1.0, health.confidence(), 1e-9);
        assertEquals(1.0, health.consistency(), 1e-9);
    }

    @Test
    void healthPenalizesInconsistencyInConsistencyBucketOnly() {
        LearningDiagnosisResult base = realisticResult();
        LearningDiagnosisResult result = withOverrides(base, null,
                LearningDiagnosisProfile.LearningFoundation.STRONG,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.LOW, null);

        DiagnosisHealth health = validator.health(result);

        assertEquals(1.0, health.completeness(), 1e-9);
        assertEquals(1.0, health.confidence(), 1e-9);
        assertTrue(health.consistency() < 1.0);
        assertTrue(health.overall() < 1.0);
    }

    @Test
    void healthNeverGoesBelowZeroEvenWithManyFindings() {
        LearningDiagnosisResult empty = new LearningDiagnosisResult(null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null);

        DiagnosisHealth health = validator.health(empty);

        assertTrue(health.completeness() >= 0.0);
        assertTrue(health.confidence() >= 0.0);
        assertTrue(health.consistency() >= 0.0);
        assertTrue(health.overall() >= 0.0);
        assertFalse(health.isHealthy());
    }
}
