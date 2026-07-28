package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionReason;

/**
 * Rule Evaluation Result (Chapter 9A).
 *
 * What exactly one {@link DecisionRule} produced for one DecisionContext:
 * whether it was satisfied, and the {@link DecisionReason} explaining
 * why. "Do NOT choose tutoring actions" -- {@code satisfied} is a plain
 * boolean fact about the context, never a recommendation. Chapter 9B is
 * the only thing allowed to turn a set of these into an action.
 */
public record RuleEvaluationResult(String ruleName, boolean satisfied, DecisionReason reason, long evaluationTimeNanos) {
}
