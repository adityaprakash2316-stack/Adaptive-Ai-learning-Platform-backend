package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionContextFactory;
import com.smart.tutor.decisioncontext.KnowledgeGraphSummary;
import com.smart.tutor.decisioncontext.RawMaterials;
import com.smart.tutor.decisioncontext.SessionSnapshot;
import com.smart.tutor.decisioncontext.config.DecisionConfiguration;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyRepository;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.prediction.PredictionResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * One test per concrete DecisionRule (Chapter 9A's six rules), each
 * exercising both the "satisfied" and "unsatisfied" branch plus the
 * "not enough data yet" branch where the rule defines one. Plain unit
 * tests -- DecisionPolicyService here is built from default-valued
 * DecisionConfiguration, same as DecisionContextValidatorTest.
 */
class DecisionRulesTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();
    private final DecisionPolicyService policyService =
            new DecisionPolicyService(new DecisionPolicyRepository(new DecisionConfiguration()));

    private PredictionResponse prediction(double confidence, double mastery) {
        PredictionResponse p = new PredictionResponse();
        p.setRequestId("req-1");
        p.setConfidence(confidence);
        p.setMastery(mastery);
        p.setDifficulty(0.5);
        return p;
    }

    private DecisionContext contextWith(PredictionResponse prediction, StudentLearningProfile profile, SessionSnapshot session) {
        RawMaterials raw = new RawMaterials(1L, session, new Concept(), prediction, null, profile, null,
                KnowledgeGraphSummary.empty(session == null ? null : session.conceptId()), List.of(), Map.of(), Map.of());
        return factory.create(raw);
    }

    // --- LowConfidenceRule ---

    @Test
    void lowConfidenceRuleSatisfiedWhenConfidenceMeetsMinimum() {
        DecisionContext context = contextWith(prediction(0.9, 0.5), null, null);
        assertTrue(new LowConfidenceRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void lowConfidenceRuleUnsatisfiedWhenBelowMinimum() {
        DecisionContext context = contextWith(prediction(0.1, 0.5), null, null);
        RuleEvaluationResult result = new LowConfidenceRule().evaluate(context, policyService);
        assertFalse(result.satisfied());
        assertEquals("LOW_CONFIDENCE", result.reason().code());
    }

    @Test
    void lowConfidenceRuleUnsatisfiedWhenNoPrediction() {
        DecisionContext context = contextWith(null, null, null);
        assertFalse(new LowConfidenceRule().evaluate(context, policyService).satisfied());
    }

    // --- WeakRetentionRule ---

    @Test
    void weakRetentionRuleSatisfiedWhenRetentionMeetsThreshold() {
        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMemoryRetentionScore(0.9);
        DecisionContext context = contextWith(prediction(0.9, 0.5), profile, null);
        assertTrue(new WeakRetentionRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void weakRetentionRuleUnsatisfiedWhenBelowThreshold() {
        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setMemoryRetentionScore(0.1);
        DecisionContext context = contextWith(prediction(0.9, 0.5), profile, null);
        assertFalse(new WeakRetentionRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void weakRetentionRuleSatisfiedWhenNoDataYet() {
        DecisionContext context = contextWith(prediction(0.9, 0.5), null, null);
        RuleEvaluationResult result = new WeakRetentionRule().evaluate(context, policyService);
        assertTrue(result.satisfied());
        assertEquals("RETENTION_UNKNOWN", result.reason().code());
    }

    // --- HighMasteryRule ---

    @Test
    void highMasteryRuleSatisfiedAtOrAboveThreshold() {
        DecisionContext context = contextWith(prediction(0.9, 0.9), null, null);
        assertTrue(new HighMasteryRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void highMasteryRuleUnsatisfiedBelowThreshold() {
        DecisionContext context = contextWith(prediction(0.9, 0.3), null, null);
        assertFalse(new HighMasteryRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void highMasteryRuleUnsatisfiedWhenNoPrediction() {
        DecisionContext context = contextWith(null, null, null);
        assertFalse(new HighMasteryRule().evaluate(context, policyService).satisfied());
    }

    // --- HintDependencyRule ---

    @Test
    void hintDependencyRuleSatisfiedWithLowUsage() {
        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setAverageHintUsage(0.0);
        SessionSnapshot session = new SessionSnapshot(1L, 5L, TutoringSession.Status.ACTIVE, 0, 1, 0);
        DecisionContext context = contextWith(prediction(0.9, 0.5), profile, session);
        assertTrue(new HintDependencyRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void hintDependencyRuleUnsatisfiedWhenSessionHintLevelAtCap() {
        SessionSnapshot session = new SessionSnapshot(1L, 5L, TutoringSession.Status.ACTIVE, 3, 1, 0);
        DecisionContext context = contextWith(prediction(0.9, 0.5), null, session);
        RuleEvaluationResult result = new HintDependencyRule().evaluate(context, policyService);
        assertFalse(result.satisfied());
        assertEquals("HINT_DEPENDENCY_SESSION", result.reason().code());
    }

    @Test
    void hintDependencyRuleSatisfiedWhenNoHistoryYet() {
        DecisionContext context = contextWith(prediction(0.9, 0.5), null, null);
        RuleEvaluationResult result = new HintDependencyRule().evaluate(context, policyService);
        assertTrue(result.satisfied());
        assertEquals("HINT_DEPENDENCY_UNKNOWN", result.reason().code());
    }

    // --- ConsistencyRule ---

    @Test
    void consistencyRuleSatisfiedAtOrAboveMinimum() {
        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setPersistenceScore(0.9);
        DecisionContext context = contextWith(prediction(0.9, 0.5), profile, null);
        assertTrue(new ConsistencyRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void consistencyRuleUnsatisfiedBelowMinimum() {
        StudentLearningProfile profile = new StudentLearningProfile();
        profile.setPersistenceScore(0.1);
        DecisionContext context = contextWith(prediction(0.9, 0.5), profile, null);
        assertFalse(new ConsistencyRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void consistencyRuleSatisfiedWhenNoHistoryYet() {
        DecisionContext context = contextWith(prediction(0.9, 0.5), null, null);
        assertTrue(new ConsistencyRule().evaluate(context, policyService).satisfied());
    }

    // --- RevisionRule ---

    @Test
    void revisionRuleSatisfiedAtOrAboveRevisionThreshold() {
        DecisionContext context = contextWith(prediction(0.9, 0.8), null, null);
        assertTrue(new RevisionRule().evaluate(context, policyService).satisfied());
    }

    @Test
    void revisionRuleUnsatisfiedBelowRevisionThreshold() {
        DecisionContext context = contextWith(prediction(0.9, 0.1), null, null);
        RuleEvaluationResult result = new RevisionRule().evaluate(context, policyService);
        assertFalse(result.satisfied());
        assertEquals("REVISION_RECOMMENDED", result.reason().code());
    }

    @Test
    void revisionRuleUnsatisfiedWhenNoPrediction() {
        DecisionContext context = contextWith(null, null, null);
        assertFalse(new RevisionRule().evaluate(context, policyService).satisfied());
    }
}
