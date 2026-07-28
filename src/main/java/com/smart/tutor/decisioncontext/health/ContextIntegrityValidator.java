package com.smart.tutor.decisioncontext.health;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Context Integrity Validator (Chapter 9A production hardening -- Context
 * Health Engine).
 *
 * Distinct from {@link com.smart.tutor.decisioncontext.DecisionValidator}
 * on purpose: DecisionValidator answers "is anything missing, and does
 * this satisfy policy?" This class answers a different question --
 * "of the values that ARE present, are any of them internally
 * inconsistent, out-of-range, or contradicting each other?" Two
 * genuinely different failure modes (an absent field vs. a present-but-
 * wrong one), so this stays a separate, independently testable class
 * rather than more branches bolted onto an already-complete Validator.
 *
 * Every finding here is WARNING or CRITICAL (never INFO) -- integrity
 * problems are never "expected for a new student" the way a missing
 * field can be, so treating any of them as merely informational would
 * hide a real defect in an upstream module (Prediction Engine, Learning
 * Profile service, Feature Store) writing bad data.
 *
 * staleThresholdMinutes is constructor-injected (rather than a literal)
 * so it can share the exact same configured value {@link
 * ContextHealthService} uses for its own freshness curve -- both read
 * {@code decision.stale-context-threshold-minutes} independently, but
 * from the same property, so the two never drift out of sync.
 */
@Component
public class ContextIntegrityValidator {

    private final long staleThresholdMinutes;

    public ContextIntegrityValidator(@Value("${decision.stale-context-threshold-minutes:30}") long staleThresholdMinutes) {
        this.staleThresholdMinutes = staleThresholdMinutes;
    }

    public List<DecisionReason> checkIntegrity(DecisionContext context) {
        List<DecisionReason> findings = new ArrayList<>();

        checkConfidenceRange(context, findings);
        checkUnitRange(context.getRetentionScore(), "retentionScore", findings);
        checkUnitRange(context.getHintDependency(), "hintDependency", findings);
        checkUnitRange(context.getConsistencyScore(), "consistencyScore", findings);
        checkSessionRanges(context, findings);
        checkConceptConsistency(context, findings);
        checkFeatureSummaryValues(context, findings);
        checkStaleTimestamp(context, findings);

        return List.copyOf(findings);
    }

    private void checkConfidenceRange(DecisionContext context, List<DecisionReason> findings) {
        if (context.getPrediction() == null) return;
        double confidence = context.getPredictionConfidence();
        if (confidence < 0.0 || confidence > 1.0) {
            findings.add(DecisionReason.critical("INTEGRITY_CONFIDENCE_OUT_OF_RANGE",
                    "Prediction confidence " + confidence + " is outside the valid [0,1] range."));
        }
    }

    private void checkUnitRange(Double value, String fieldName, List<DecisionReason> findings) {
        if (value == null) return;
        if (value < 0.0 || value > 1.0) {
            findings.add(DecisionReason.warning("INTEGRITY_" + fieldName.toUpperCase() + "_OUT_OF_RANGE",
                    fieldName + " value " + value + " is outside the expected [0,1] range."));
        }
    }

    private void checkSessionRanges(DecisionContext context, List<DecisionReason> findings) {
        var session = context.getSession();
        if (session == null) return;
        if (session.hintLevel() < 0 || session.hintLevel() > 3) {
            findings.add(DecisionReason.warning("INTEGRITY_HINT_LEVEL_OUT_OF_RANGE",
                    "Session hintLevel " + session.hintLevel() + " is outside the expected [0,3] range."));
        }
        if (session.attemptCount() < 0) {
            findings.add(DecisionReason.warning("INTEGRITY_NEGATIVE_ATTEMPT_COUNT",
                    "Session attemptCount " + session.attemptCount() + " cannot be negative."));
        }
        if (session.verificationRound() < 0 || session.verificationRound() > 3) {
            findings.add(DecisionReason.warning("INTEGRITY_VERIFICATION_ROUND_OUT_OF_RANGE",
                    "Session verificationRound " + session.verificationRound() + " is outside the expected [0,3] range."));
        }
    }

    /** "Conflicting information": the session and the knowledge graph summary disagree about
     * which concept is current, which would mean the wrong concept's prerequisites/study path
     * were resolved for this student. */
    private void checkConceptConsistency(DecisionContext context, List<DecisionReason> findings) {
        var session = context.getSession();
        var kg = context.getKnowledgeGraph();
        if (session == null || kg == null || session.conceptId() == null || kg.currentConceptId() == null) return;
        if (!session.conceptId().equals(kg.currentConceptId())) {
            findings.add(DecisionReason.critical("INTEGRITY_CONCEPT_MISMATCH",
                    "Session conceptId " + session.conceptId() + " does not match KnowledgeGraphSummary conceptId "
                            + kg.currentConceptId() + " -- context may have been assembled from mismatched inputs."));
        }
    }

    private void checkFeatureSummaryValues(DecisionContext context, List<DecisionReason> findings) {
        Map<String, Double> features = context.getFeatureSummary();
        if (features == null) return;
        for (Map.Entry<String, Double> entry : features.entrySet()) {
            Double value = entry.getValue();
            if (value == null || value.isNaN() || value.isInfinite()) {
                findings.add(DecisionReason.warning("INTEGRITY_INVALID_FEATURE_VALUE",
                        "Feature '" + entry.getKey() + "' has a non-finite or null value: " + value + "."));
            }
        }
    }

    /** "Detect stale context" -- present as a WARNING-level integrity finding here (the
     * ContextHealthService turns the same signal into the numeric Freshness Score); shares the
     * same configured staleThresholdMinutes as ContextHealthService so the two stay consistent
     * without one depending on the other. */
    private void checkStaleTimestamp(DecisionContext context, List<DecisionReason> findings) {
        if (context.getCurrentTimestamp() == null) return;
        long minutesOld = java.time.Duration.between(context.getCurrentTimestamp(), java.time.LocalDateTime.now()).toMinutes();
        if (minutesOld > staleThresholdMinutes) {
            findings.add(DecisionReason.warning("INTEGRITY_STALE_CONTEXT",
                    "DecisionContext was generated " + minutesOld + " minutes ago and may no longer reflect the student's current state."));
        }
    }
}
