package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.springframework.stereotype.Component;

/**
 * Hint Dependency Rule (Chapter 9A).
 *
 * Satisfied when the student's normalized hint dependency (see
 * DecisionContextFactory's javadoc on how averageHintUsage becomes a
 * 0-1 reading) stays under the {@code maxHintCount} policy re-expressed
 * as a fraction of MAX_HINT_LEVEL. Also checks the *current session's*
 * live hint level directly against the policy's raw count, since a
 * single session already at the cap is a more immediate concern than
 * the longer-run average.
 */
@Component
public class HintDependencyRule implements DecisionRule {

    private static final int MAX_HINT_LEVEL = 3;

    @Override
    public String name() { return "HintDependencyRule"; }

    @Override
    public String description() { return "Flags high hint dependency, either long-run (profile average) or in the live session."; }

    @Override
    public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
        long start = System.nanoTime();
        double maxHintCount = policies.maxHintCount();

        if (context.getSession() != null && context.getSession().hintLevel() >= maxHintCount) {
            return result(start, false, DecisionReason.warning("HINT_DEPENDENCY_SESSION",
                    "Current session hint level " + context.getSession().hintLevel() + " has reached the maximum of " + maxHintCount + "."));
        }

        Double hintDependency = context.getHintDependency();
        if (hintDependency == null) {
            return result(start, true, DecisionReason.info("HINT_DEPENDENCY_UNKNOWN",
                    "No hint usage history available yet."));
        }

        double normalizedMax = Math.min(1.0, maxHintCount / MAX_HINT_LEVEL);
        boolean satisfied = hintDependency < normalizedMax;
        DecisionReason reason = satisfied
                ? DecisionReason.info("HINT_DEPENDENCY_OK", "Hint dependency " + hintDependency + " is within the acceptable range.")
                : DecisionReason.warning("HIGH_HINT_DEPENDENCY", "Hint dependency " + hintDependency + " exceeds acceptable range " + normalizedMax + ".");
        return result(start, satisfied, reason);
    }

    private RuleEvaluationResult result(long startNanos, boolean satisfied, DecisionReason reason) {
        return new RuleEvaluationResult(name(), satisfied, reason, System.nanoTime() - startNanos);
    }
}
