package com.smart.tutor.decisioncontext.rule;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.policy.DecisionPolicyService;

/**
 * Decision Rule (Chapter 9A).
 *
 * "Represent reusable evaluation rules... every rule should be
 * independent. Avoid long if-else chains." Each implementation answers
 * exactly one true/false question about a DecisionContext, reading
 * thresholds from {@link DecisionPolicyService} rather than hardcoding
 * them, and returns a {@link RuleEvaluationResult} -- never a tutoring
 * action. {@link DecisionRuleEngine} discovers every Spring-managed
 * DecisionRule bean automatically, so adding a new rule never requires
 * editing the engine.
 */
public interface DecisionRule {

    /** Stable, human-readable identity for this rule -- used as the key in satisfied/failed rule lists. */
    String name();

    /** One-line description of what this rule checks, surfaced in DTOs/audit rows. */
    String description();

    /** Pure evaluation -- reads the context and policies, never mutates either, never throws for
     * "missing data" (a rule that can't be meaningfully evaluated should return satisfied=true
     * with an INFO-level reason saying so; DecisionValidator is where missing-data findings live). */
    RuleEvaluationResult evaluate(DecisionContext context, DecisionPolicyService policies);
}
