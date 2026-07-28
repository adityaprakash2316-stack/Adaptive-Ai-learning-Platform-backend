package com.smart.tutor.decisioncontext.pipeline;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.ValidationReport;
import com.smart.tutor.decisioncontext.health.ContextHealthReport;
import com.smart.tutor.decisioncontext.policy.PolicyEvaluationResult;
import com.smart.tutor.decisioncontext.rule.RuleEvaluationReport;
import com.smart.tutor.decisioncontext.snapshot.DecisionContextSnapshot;
import com.smart.tutor.decisioncontext.version.ContextVersion;

/**
 * Pipeline Result (Chapter 9A production hardening -- Context Pipeline
 * Orchestrator).
 *
 * Everything one call to {@link DecisionContextPipeline#run} produces:
 * the DecisionContext itself, every report generated along the way
 * (validation, policy, rules, health), its version stamp, the snapshot
 * row written for it, whether it was a cache hit, and the per-step
 * timing. Never a "decision" or "action" -- same boundary every other
 * class in this chapter observes.
 */
public record PipelineResult(
        DecisionContext context,
        ValidationReport validationReport,
        PolicyEvaluationResult policyResult,
        RuleEvaluationReport ruleReport,
        ContextHealthReport healthReport,
        ContextVersion version,
        DecisionContextSnapshot snapshot,
        boolean cacheHit,
        PipelineMetrics metrics
) {
}
