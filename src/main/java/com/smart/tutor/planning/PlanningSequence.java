package com.smart.tutor.planning;

import java.util.List;
import java.util.Optional;

/**
 * Planning Sequence (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Orders the teaching stages {@link ExecutionPlanner} produces into the finished lesson
 * flow. Position lookups ({@link #positionOf(PlanningStep.StageType)}) are how {@link
 * PlanningFactory} derives the blueprint's practice/assessment/revision positions without
 * either class needing to know how the sequence was assembled.
 */
public record PlanningSequence(List<PlanningStep> steps) {

    public PlanningSequence {
        steps = steps == null ? List.of() : List.copyOf(steps);
    }

    public int size() {
        return steps.size();
    }

    /**
     * 1-based position of the first step matching {@code stage}, or empty if the flow never
     * visits that stage (e.g. a Visual Learning flow with no {@code REVISION} step).
     */
    public Optional<Integer> positionOf(PlanningStep.StageType stage) {
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).stage() == stage) {
                return Optional.of(i + 1);
            }
        }
        return Optional.empty();
    }
}
