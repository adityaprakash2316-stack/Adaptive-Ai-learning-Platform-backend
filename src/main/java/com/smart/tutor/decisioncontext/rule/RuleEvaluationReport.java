package com.smart.tutor.decisioncontext.rule;

import java.util.List;

/**
 * Rule Evaluation Report (Chapter 9A).
 *
 * The chapter brief's "Rule Engine Output" section, restated: "Instead
 * of Decision, return Satisfied Rules, Failed Rules." This is exactly
 * that pairing, plus per-rule detail and timing so {@link
 * com.smart.tutor.decisioncontext.DecisionContextMetrics} doesn't need
 * to re-derive counts from the raw list.
 */
public record RuleEvaluationReport(List<RuleEvaluationResult> results, long totalEvaluationTimeNanos) {

    public List<String> satisfiedRuleNames() {
        return results.stream().filter(RuleEvaluationResult::satisfied).map(RuleEvaluationResult::ruleName).toList();
    }

    public List<String> failedRuleNames() {
        return results.stream().filter(r -> !r.satisfied()).map(RuleEvaluationResult::ruleName).toList();
    }

    public int satisfiedCount() { return satisfiedRuleNames().size(); }

    public int failedCount() { return failedRuleNames().size(); }
}
