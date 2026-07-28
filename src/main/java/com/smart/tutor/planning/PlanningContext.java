package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategyType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Planning Context (Chapter 9E -- Execution Planning Engine).
 *
 * <p>The single extraction boundary for this chapter. {@link #from(StrategyResult)} is the
 * only place anywhere in the {@code planning} package that a {@link StrategyResult} is
 * touched -- every field this engine needs is copied out here, once, into a plain, immutable
 * snapshot with no live reference back to {@code StrategyResult}, {@code StrategyConfidence},
 * {@code StrategyRanking}, or anything further upstream ({@code DecisionContext}, {@code
 * ReasoningResult}, {@code LearningDiagnosisResult}). Every other class in this package --
 * {@link PlanningAnalyzer}, {@link ExecutionPlanner}, {@link PlanningFactory}, {@link
 * ExecutionPlanningEngine} -- takes a {@code PlanningContext}, never a {@code StrategyResult},
 * which is what keeps the chapter's "receives ONLY StrategyResult" input boundary mechanically
 * enforced rather than just documented. Mirrors {@code StrategyContext}'s own role as the
 * extraction boundary in front of {@code LearningDiagnosisResult} in Chapter 9D.
 */
public record PlanningContext(
        String strategyId,
        Long studentId,
        Long sessionId,
        String diagnosisId,
        StrategyType selectedStrategy,
        double strategyConfidenceOverall,
        boolean strategyReliable,
        double rankingScore,
        String selectionReason,
        List<StrategyType> alternativeStrategies,
        LocalDateTime strategySelectedAt) {

    public PlanningContext {
        Objects.requireNonNull(strategyId, "strategyId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(selectedStrategy, "selectedStrategy");
        alternativeStrategies = alternativeStrategies == null ? List.of() : List.copyOf(alternativeStrategies);
    }

    /**
     * Copies every field this chapter needs out of a {@link StrategyResult}. Called exactly
     * once, at the top of {@link ExecutionPlanningEngine#plan(StrategyResult)} -- nothing below
     * that call ever sees the {@code StrategyResult} itself again.
     */
    public static PlanningContext from(StrategyResult result) {
        Objects.requireNonNull(result, "result");
        return new PlanningContext(
                result.strategyId(),
                result.studentId(),
                result.sessionId(),
                result.diagnosisId(),
                result.selectedStrategy(),
                result.confidence().overall(),
                result.confidence().isReliable(),
                result.rankingScore(),
                result.selectionReason(),
                result.alternativeStrategies(),
                result.timestamp());
    }

    public boolean hasAlternatives() {
        return !alternativeStrategies.isEmpty();
    }
}
