package com.smart.tutor.decisioncontext.pipeline;

/**
 * Pipeline Step (Chapter 9A production hardening -- Context Pipeline
 * Orchestrator).
 *
 * The exact nine stages the chapter brief lists, in order: Collect,
 * Assemble, Validate, Policy Evaluation, Rule Evaluation, Health Check,
 * Cache, Audit, Snapshot -- {@link DecisionContextPipeline} runs them in
 * this enum's declared order and nothing else decides that order.
 * "Return Context" isn't its own enum constant since it isn't a unit of
 * work with a duration to measure -- it's simply what the pipeline
 * method returns once every step above has run.
 */
public enum PipelineStep {
    COLLECT,
    ASSEMBLE,
    VALIDATE,
    POLICY_EVALUATION,
    RULE_EVALUATION,
    HEALTH_CHECK,
    CACHE,
    AUDIT,
    SNAPSHOT
}
