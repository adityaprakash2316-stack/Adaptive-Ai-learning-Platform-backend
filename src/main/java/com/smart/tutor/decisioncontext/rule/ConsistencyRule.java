package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.springframework.stereotype.Component;

/**
 * Consistency Rule (Chapter 9A).
 *
 * Satisfied when {@code consistencyScore} (StudentLearningProfile's
 * persistenceScore -- the fraction of sessions pushed through to
 * MASTERED, see DecisionContextFactory's javadoc) meets {@code
 * minConsistencyScore}. A null score (no terminal sessions yet) is
 * treated as satisfied -- not enough history to call a student
 * inconsistent.
 */
@Component
public class ConsistencyRule implements DecisionRule {

    @Override
    public String name() { return "ConsistencyRule"; }

    @Override
    public String description() { return "Flags when Consistency Score is below the configured minimum."; }

    @Override
    public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
        long start = System.nanoTime();
        Double consistency = context.getConsistencyScore();
        double threshold = policies.minConsistencyScore();

        if (consistency == null) {
            return result(start, true, DecisionReason.info("CONSISTENCY_UNKNOWN",
                    "No completed sessions yet -- not enough history to assess consistency."));
        }

        boolean satisfied = consistency >= threshold;
        DecisionReason reason = satisfied
                ? DecisionReason.info("CONSISTENCY_OK", "Consistency score " + consistency + " meets minimum " + threshold + ".")
                : DecisionReason.warning("LOW_CONSISTENCY", "Consistency score " + consistency + " is below minimum " + threshold + ".");
        return result(start, satisfied, reason);
    }

    private RuleEvaluationResult result(long startNanos, boolean satisfied, DecisionReason reason) {
        return new RuleEvaluationResult(name(), satisfied, reason, System.nanoTime() - startNanos);
    }
}
