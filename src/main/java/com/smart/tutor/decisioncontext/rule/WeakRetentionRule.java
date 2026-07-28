package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.springframework.stereotype.Component;

/**
 * Weak Retention Rule (Chapter 9A).
 *
 * Satisfied when {@code retentionScore} (StudentLearningProfile's
 * memoryRetentionScore) is at or above {@code weakRetentionThreshold}.
 * A null retention score (no learning profile yet) is treated as
 * "not enough data to flag weak retention" -- satisfied=true with an
 * INFO reason -- since asserting weak retention with zero evidence
 * would be a false positive, not a safe default.
 */
@Component
public class WeakRetentionRule implements DecisionRule {

    @Override
    public String name() { return "WeakRetentionRule"; }

    @Override
    public String description() { return "Flags when Retention Score is below the configured weak-retention threshold."; }

    @Override
    public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
        long start = System.nanoTime();
        Double retention = context.getRetentionScore();
        double threshold = policies.weakRetentionThreshold();

        if (retention == null) {
            return result(start, true, DecisionReason.info("RETENTION_UNKNOWN",
                    "No retention score available yet -- not enough behavior history."));
        }

        boolean satisfied = retention >= threshold;
        DecisionReason reason = satisfied
                ? DecisionReason.info("RETENTION_OK", "Retention score " + retention + " meets threshold " + threshold + ".")
                : DecisionReason.warning("WEAK_RETENTION", "Retention score " + retention + " is below threshold " + threshold + ".");
        return result(start, satisfied, reason);
    }

    private RuleEvaluationResult result(long startNanos, boolean satisfied, DecisionReason reason) {
        return new RuleEvaluationResult(name(), satisfied, reason, System.nanoTime() - startNanos);
    }
}
