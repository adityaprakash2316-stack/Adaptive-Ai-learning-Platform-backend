package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;
import org.springframework.stereotype.Component;

/**
 * Revision Rule (Chapter 9A).
 *
 * Satisfied when the current prediction's mastery score is at or above
 * {@code revisionThreshold} -- i.e. "no revision/recap concern." Below
 * the threshold suggests the student's grasp of the current concept is
 * shaky enough that Chapter 9B may want to schedule a revision pass
 * rather than moving forward. Deliberately mastery-based (not
 * masteryTrend) since a revision decision is about "is the level low
 * right now," not "is it trending up or down."
 */
@Component
public class RevisionRule implements DecisionRule {

    @Override
    public String name() { return "RevisionRule"; }

    @Override
    public String description() { return "Flags when the current mastery score is below the configured revision threshold."; }

    @Override
    public RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies) {
        long start = System.nanoTime();
        double threshold = policies.revisionThreshold();

        if (context.getPrediction() == null) {
            return result(start, false, DecisionReason.warning("REVISION_NO_PREDICTION",
                    "No prediction available to evaluate mastery against."));
        }

        double mastery = context.getPrediction().getMastery();
        boolean satisfied = mastery >= threshold;
        DecisionReason reason = satisfied
                ? DecisionReason.info("REVISION_NOT_NEEDED", "Mastery score " + mastery + " is at or above revision threshold " + threshold + ".")
                : DecisionReason.warning("REVISION_RECOMMENDED", "Mastery score " + mastery + " is below revision threshold " + threshold + ".");
        return result(start, satisfied, reason);
    }

    private RuleEvaluationResult result(long startNanos, boolean satisfied, DecisionReason reason) {
        return new RuleEvaluationResult(name(), satisfied, reason, System.nanoTime() - startNanos);
    }
}
