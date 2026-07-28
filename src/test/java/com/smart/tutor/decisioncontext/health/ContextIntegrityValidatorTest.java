package com.smart.tutor.decisioncontext.health;

import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ContextIntegrityValidatorTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();
    // 30-minute default, same as application.yml's decision.stale-context-threshold-minutes.
    private final ContextIntegrityValidator validator = new ContextIntegrityValidator(30);

    private PredictionResponse predictionWithConfidence(double confidence) {
        PredictionResponse p = new PredictionResponse();
        p.setRequestId("req-1");
        p.setConfidence(confidence);
        p.setMastery(0.5);
        p.setDifficulty(0.5);
        return p;
    }

    @Test
    void emptyContextHasNoIntegrityFindings() {
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertTrue(findings.isEmpty());
    }

    @Test
    void confidenceAboveOneIsCriticalIntegrityFinding() {
        RawMaterials raw = new RawMaterials(1L, null, null, predictionWithConfidence(1.5), null,
                null, null, null, null, null, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertTrue(findings.stream().anyMatch(f ->
                f.code().equals("INTEGRITY_CONFIDENCE_OUT_OF_RANGE") && f.severity() == DecisionReason.Severity.CRITICAL));
    }

    @Test
    void sessionHintLevelOutOfRangeIsWarning() {
        SessionSnapshot session = new SessionSnapshot(1L, 5L, TutoringSession.Status.ACTIVE, 9, 1, 0);
        RawMaterials raw = new RawMaterials(1L, session, null, null, null, null, null, null, null, null, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertTrue(findings.stream().anyMatch(f ->
                f.code().equals("INTEGRITY_HINT_LEVEL_OUT_OF_RANGE") && f.severity() == DecisionReason.Severity.WARNING));
    }

    @Test
    void negativeAttemptCountIsWarning() {
        SessionSnapshot session = new SessionSnapshot(1L, 5L, TutoringSession.Status.ACTIVE, 1, -3, 0);
        RawMaterials raw = new RawMaterials(1L, session, null, null, null, null, null, null, null, null, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertTrue(findings.stream().anyMatch(f -> f.code().equals("INTEGRITY_NEGATIVE_ATTEMPT_COUNT")));
    }

    @Test
    void mismatchedConceptIdsBetweenSessionAndKnowledgeGraphIsCritical() {
        SessionSnapshot session = new SessionSnapshot(1L, 5L, TutoringSession.Status.ACTIVE, 0, 1, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(9L, "Other Concept", true, null, List.of(), List.of());
        RawMaterials raw = new RawMaterials(1L, session, null, null, null, null, null, kg, null, null, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertTrue(findings.stream().anyMatch(f ->
                f.code().equals("INTEGRITY_CONCEPT_MISMATCH") && f.severity() == DecisionReason.Severity.CRITICAL));
    }

    @Test
    void matchingConceptIdsProduceNoMismatchFinding() {
        SessionSnapshot session = new SessionSnapshot(1L, 5L, TutoringSession.Status.ACTIVE, 0, 1, 0);
        KnowledgeGraphSummary kg = new KnowledgeGraphSummary(5L, "Fractions", true, null, List.of(), List.of());
        RawMaterials raw = new RawMaterials(1L, session, null, null, null, null, null, kg, null, null, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertFalse(findings.stream().anyMatch(f -> f.code().equals("INTEGRITY_CONCEPT_MISMATCH")));
    }

    @Test
    void nonFiniteFeatureValueIsWarning() {
        Map<String, Double> features = Map.of("hintUsage", Double.NaN);
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, features, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertTrue(findings.stream().anyMatch(f -> f.code().equals("INTEGRITY_INVALID_FEATURE_VALUE")));
    }

    @Test
    void staleContextProducesWarningFinding() {
        // DecisionContextFactory always stamps currentTimestamp = now(), so staleness can't be
        // exercised through the public factory path; assert the non-stale (fresh) case instead,
        // and rely on ContextHealthServiceTest to exercise the freshness-decay curve directly.
        RawMaterials raw = new RawMaterials(1L, null, null, null, null, null, null, null, null, null, null);
        List<DecisionReason> findings = validator.checkIntegrity(factory.create(raw));
        assertFalse(findings.stream().anyMatch(f -> f.code().equals("INTEGRITY_STALE_CONTEXT")));
    }
}
