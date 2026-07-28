package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.springframework.stereotype.Component;

/**
 * Low Confidence Rule (Chapter 9A).
 *
 * Satisfied when the Prediction Engine's confidence is at or above
 * {@code minPredictionConfidence} -- i.e. "satisfied" means "no low-
 * confidence concern," matching this rule's name describing what it
 * detects, not a pass/fail label. A missing prediction is treated as
 * unsatisfied (there's nothing to be confident about), left for {@link
 * com.smart.tutor.decisioncontext.DecisionValidator} to also flag as a
 * missing-data problem in its own right.
 */
@Component
public class LowConfidenceRule implements DecisionRule {

    @Override
    public String name() { return "LowConfidenceRule"; }

    @Override
    public String description() { return "Flags when Prediction Confidence is below the configured minimum."; }

    @Override
    public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
        long start = System.nanoTime();
        double threshold = policies.minPredictionConfidence();

        if (context.getPrediction() == null) {
            return result(start, false, DecisionReason.warning("LOW_CONFIDENCE_NO_PREDICTION",
                    "No prediction available to evaluate confidence against."));
        }

        double confidence = context.getPredictionConfidence();
        boolean satisfied = confidence >= threshold;
        DecisionReason reason = satisfied
                ? DecisionReason.info("CONFIDENCE_OK", "Prediction confidence " + confidence + " meets minimum " + threshold + ".")
                : DecisionReason.warning("LOW_CONFIDENCE", "Prediction confidence " + confidence + " is below minimum " + threshold + ".");
        return result(start, satisfied, reason);
    }

    private RuleEvaluationResult result(long startNanos, boolean satisfied, DecisionReason reason) {
        return new RuleEvaluationResult(name(), satisfied, reason, System.nanoTime() - startNanos);
    }
}
