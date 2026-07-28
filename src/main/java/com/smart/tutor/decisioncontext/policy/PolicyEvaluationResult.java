package com.smart.tutor.decisioncontext.policy;

import com.smart.tutor.decisioncontext.DecisionReason;

import java.util.List;

/**
 * Policy Evaluation Result (Chapter 9A).
 *
 * "Policy Results" as required by the chapter brief's Rule Engine
 * Output section -- which named policies were checked against the
 * DecisionContext, and whether each was satisfied, alongside a {@link
 * DecisionReason} explaining any violation. Produced by {@link
 * com.smart.tutor.decisioncontext.DecisionValidator} (policy checks are
 * one part of what it validates); never itself chosen between or acted
 * on here.
 */
public record PolicyEvaluationResult(List<String> satisfiedPolicies, List<DecisionReason> violations) {

    public static PolicyEvaluationResult empty() {
        return new PolicyEvaluationResult(List.of(), List.of());
    }

    public boolean allSatisfied() {
        return violations.isEmpty();
    }
}
