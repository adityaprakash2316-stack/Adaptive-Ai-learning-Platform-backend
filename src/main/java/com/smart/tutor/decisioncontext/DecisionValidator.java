package com.smart.tutor.decisioncontext;

import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import com.smart.tutor.decisioncontext.policy.PolicyEvaluationResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Decision Context Validator (Chapter 9A).
 *
 * Checks a freshly-assembled {@link DecisionContext} for exactly the
 * gaps the chapter brief lists: "Missing Prediction, Missing
 * Explanation, Invalid Learning Profile, Invalid Session, Low
 * Confidence, Missing Memory, Missing Knowledge Graph, Invalid Feature
 * Summary, Policy Violations." Produces a {@link ValidationReport} --
 * it does not repair, fall back, or decide anything; a context with
 * CRITICAL findings is still returned as-is, just marked invalid, so
 * the caller (this chapter's own controller, eventually Chapter 9B) can
 * choose what "invalid" means for it.
 *
 * Missing Prediction is the only CRITICAL-by-default finding -- Chapter
 * 9B fundamentally cannot reason without one. Missing Explanation /
 * Memory / Knowledge Graph / feature history are WARNING-level: real,
 * worth surfacing, but a brand-new student legitimately has none of
 * these yet, and treating that as fatal would make the very first
 * session for every student un-decidable.
 */
@Component
public class DecisionValidator {

    private final DecisionPolicyService policyService;

    public DecisionValidator(DecisionPolicyService policyService) {
        this.policyService = policyService;
    }

    public ValidationReport validate(DecisionContext context) {
        List<DecisionReason> findings = new ArrayList<>();

        if (context.getPrediction() == null) {
            findings.add(DecisionReason.critical("MISSING_PREDICTION", "DecisionContext has no Prediction -- Chapter 9B cannot reason without one."));
        } else if (context.getPredictionConfidence() < policyService.minPredictionConfidence()) {
            findings.add(DecisionReason.warning("LOW_CONFIDENCE",
                    "Prediction confidence " + context.getPredictionConfidence()
                            + " is below the configured minimum " + policyService.minPredictionConfidence() + "."));
        }

        if (context.getExplanation() == null) {
            findings.add(DecisionReason.warning("MISSING_EXPLANATION", "No Explainability record found for this student/session yet."));
        }

        if (context.getLearningProfile() == null) {
            findings.add(DecisionReason.warning("MISSING_LEARNING_PROFILE", "No Student Learning Profile computed yet."));
        } else if (!isValidLearningProfile(context)) {
            findings.add(DecisionReason.warning("INVALID_LEARNING_PROFILE", "Student Learning Profile is present but carries no usable signal yet (all core fields null)."));
        }

        if (context.getSession() == null) {
            findings.add(DecisionReason.info("MISSING_SESSION", "No live TutoringSession scoped to this context (student-level context only)."));
        } else if (!isValidSession(context)) {
            findings.add(DecisionReason.warning("INVALID_SESSION", "Session hint level, attempt count, or verification round is out of the expected range."));
        }

        if (context.getMemoryContext() == null) {
            findings.add(DecisionReason.warning("MISSING_MEMORY", "Memory Manager returned no MemoryContext for this student."));
        }

        if (context.getKnowledgeGraph() == null || context.getKnowledgeGraph().currentConceptId() == null) {
            findings.add(DecisionReason.warning("MISSING_KNOWLEDGE_GRAPH", "No current concept resolved -- Knowledge Graph context is empty."));
        }

        if (context.getFeatureSummary() == null || context.getFeatureSummary().isEmpty()) {
            findings.add(DecisionReason.warning("INVALID_FEATURE_SUMMARY", "No Feature Store vector found for this student/session."));
        }

        PolicyEvaluationResult policyResult = evaluatePolicies(context);
        findings.addAll(policyResult.violations());

        boolean valid = findings.stream().noneMatch(f -> f.severity() == DecisionReason.Severity.CRITICAL);
        return new ValidationReport(valid, List.copyOf(findings));
    }

    /** Policy checks that aren't already covered by a DecisionRule (rules are Chapter 9A's
     * reusable evaluations; this is specifically the chapter brief's "Policy Violations" bullet
     * under DecisionValidator's own responsibilities). */
    public PolicyEvaluationResult evaluatePolicies(DecisionContext context) {
        List<String> satisfied = new ArrayList<>();
        List<DecisionReason> violations = new ArrayList<>();

        if (context.getSession() != null) {
            if (context.getSession().hintLevel() > policyService.maxHintCount()) {
                violations.add(DecisionReason.warning("POLICY_MAX_HINT_COUNT_EXCEEDED",
                        "Session hint level " + context.getSession().hintLevel() + " exceeds policy maxHintCount " + policyService.maxHintCount() + "."));
            } else {
                satisfied.add("maxHintCount");
            }
        }

        if (context.getConsistencyScore() != null) {
            if (context.getConsistencyScore() < policyService.minConsistencyScore()) {
                violations.add(DecisionReason.warning("POLICY_MIN_CONSISTENCY_VIOLATED",
                        "Consistency score " + context.getConsistencyScore() + " is below policy minConsistencyScore " + policyService.minConsistencyScore() + "."));
            } else {
                satisfied.add("minConsistencyScore");
            }
        }

        return new PolicyEvaluationResult(List.copyOf(satisfied), List.copyOf(violations));
    }

    private boolean isValidLearningProfile(DecisionContext context) {
        var profile = context.getLearningProfile();
        return profile.getLearningVelocity() != null || profile.getMemoryRetentionScore() != null
                || profile.getMasteryTrend() != null || profile.getConfidenceTrend() != null;
    }

    private boolean isValidSession(DecisionContext context) {
        SessionSnapshot session = context.getSession();
        return session.hintLevel() >= 0 && session.hintLevel() <= 3
                && session.attemptCount() >= 0
                && session.verificationRound() >= 0 && session.verificationRound() <= 3;
    }
}
