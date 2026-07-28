package com.smart.tutor.planning;

import java.util.List;

/**
 * Planning Summary (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Teacher-facing explanation of a {@link PlanningBlueprint} -- one headline sentence plus a
 * short list of highlights. Mirrors {@code StrategySummary}'s shape exactly (see {@code
 * StrategyFactoryTest#buildTeacherSummaryHeadlineMentionsStudentIdAndAlternatives}).
 */
public record PlanningSummary(String headline, List<String> highlights) {

    public PlanningSummary {
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public static PlanningSummary of(String headline, List<String> highlights) {
        return new PlanningSummary(headline, highlights);
    }
}
