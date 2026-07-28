package com.smart.tutor.event;

import com.smart.tutor.strategy.StrategyType;

/**
 * Planning Completed Event (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Published last by {@code ExecutionPlanningService#plan}, once the blueprint has been
 * stored, audited, and folded into {@code PlanningMetrics} -- the terminal success event of the
 * planning lifecycle. Downstream consumers (e.g. Chapter 9F's Execution Plan Generator) can
 * treat this as the signal that a {@code PlanningBlueprint} is fully committed and safe to
 * fetch by {@code blueprintId}.
 */
public record PlanningCompletedEvent(String blueprintId, Long studentId, StrategyType selectedStrategy) {
}
