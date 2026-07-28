package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.springframework.stereotype.Component;

/**
 * High Mastery Rule (Chapter 9A).
 *
 * Satisfied when the Prediction Engine's mastery score is at or above
 * {@code highMasteryThreshold} -- the signal Chapter 9B would use to
 * consider advancing the student rather than reinforcing. Reads
 * mastery from the live Prediction, not StudentLearningProfile's
 * masteryTrend (a delta, not a level) -- see DecisionContext's javadoc
 * on why those two stay distinct fields.
 */
@Component
public class HighMasteryRule implements DecisionRule {

    @Override
    public String name() { return "HighMasteryRule"; }

    @Override
    public String description() { return "Flags when the current mastery score is at or above the configured high-mastery threshold."; }

    @Override
    public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
        long start = System.nanoTime();
        double threshold = policies.highMasteryThreshold();

        if (context.getPrediction() == null) {
            return result(start, false, DecisionReason.warning("HIGH_MASTERY_NO_PREDICTION",
                    "No prediction available to evaluate mastery against."));
        }

        double mastery = context.getPrediction().getMastery();
        boolean satisfied = mastery >= threshold;
        DecisionReason reason = satisfied
                ? DecisionReason.info("HIGH_MASTERY", "Mastery score " + mastery + " meets high-mastery threshold " + threshold + ".")
                : DecisionReason.info("MASTERY_BELOW_HIGH_THRESHOLD", "Mastery score " + mastery + " is below high-mastery threshold " + threshold + ".");
        return result(start, satisfied, reason);
    }

    private RuleEvaluationResult result(long startNanos, boolean satisfied, DecisionReason reason) {
        return new RuleEvaluationResult(name(), satisfied, reason, System.nanoTime() - startNanos);
    }
}
