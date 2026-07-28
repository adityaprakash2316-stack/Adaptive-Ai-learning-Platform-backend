package com.smart.tutor.decisioncontext.policy;

/**
 * Decision Policy (Chapter 9A).
 *
 * One named, configurable threshold -- "Policies should never be
 * hardcoded. Load them from configuration." per the chapter brief. A
 * DecisionPolicy is a value, not a rule: it doesn't know how to evaluate
 * anything against a DecisionContext (that's {@link
 * com.smart.tutor.decisioncontext.rule.DecisionRule}'s job) -- it is
 * just the number/flag a rule or {@link com.smart.tutor.decisioncontext.DecisionValidator} reads instead
 * of an inline literal, so a teacher/admin changing "maximum hint count"
 * from 3 to 2 is a config edit, not a redeploy.
 */
public record DecisionPolicy(String name, double value, boolean enabled, String description) {

    public DecisionPolicy {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("DecisionPolicy name must not be blank");
        }
    }
}
