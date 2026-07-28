package com.smart.tutor.decisioncontext.pipeline;

import java.util.Map;

/**
 * Pipeline Metrics (Chapter 9A production hardening -- Context Pipeline
 * Orchestrator).
 *
 * Per-step timing for exactly one {@link DecisionContextPipeline} run --
 * distinct from {@code DecisionContextMetrics} (cumulative, process-wide
 * counters) and {@code ContextObservabilityService} (also cumulative);
 * this is the per-call trace a caller can inspect to see where one
 * particular pipeline execution spent its time, e.g. for a slow-request
 * investigation.
 */
public record PipelineMetrics(Map<PipelineStep, Long> stepDurationsNanos, long totalDurationNanos) {

    public double stepDurationMillis(PipelineStep step) {
        Long nanos = stepDurationsNanos.get(step);
        return nanos == null ? 0.0 : nanos / 1_000_000.0;
    }

    public double totalDurationMillis() {
        return totalDurationNanos / 1_000_000.0;
    }
}
