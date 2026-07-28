package com.smart.tutor.execution;

import java.util.List;

/**
 * Execution Summary (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Teacher-facing explanation of an {@link ExecutionPlan} -- one headline sentence plus a
 * short list of highlights (step count, checkpoint count, estimated duration, stage coverage).
 * Mirrors {@code PlanningSummary}'s shape exactly, which itself mirrors {@code StrategySummary}.
 */
public record ExecutionSummary(String headline, List<String> highlights) {

    public ExecutionSummary {
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static ExecutionSummary of(String headline, List<String> highlights) {
        return new ExecutionSummary(headline, highlights);
    }
}
