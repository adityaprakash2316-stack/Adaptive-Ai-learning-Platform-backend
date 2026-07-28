package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyConfidence;
import com.smart.tutor.strategy.StrategyEvaluation;
import com.smart.tutor.strategy.StrategyExplanation;
import com.smart.tutor.strategy.StrategyRanking;
import com.smart.tutor.strategy.StrategyResult;
import com.smart.tutor.strategy.StrategyScore;
import com.smart.tutor.strategy.StrategySummary;
import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link PlanningContext}.
 *
 * <p>Verifies {@link PlanningContext#from(StrategyResult)} is a faithful, one-shot copy of the
 * fields this chapter is allowed to read from {@code StrategyResult} (see the brief's INPUT
 * section), and that the record's own invariants (non-null required fields, defensive list
 * copy) hold.
 */
class PlanningContextTest {

    private StrategyResult sampleResult(List<StrategyType> alternatives) {
        StrategyEvaluation evaluation = new StrategyEvaluation(StrategyType.VISUAL_LEARNING,
                new StrategyScore(0.91, 0.91, 0.82, 0.82), "Best fit for visual learners");
        return new StrategyResult(
                "strategy-1",
                42L,
                7L,
                "diagnosis-1",
                new StrategyConfidence(0.82),
                StrategyType.VISUAL_LEARNING,
                0.91,
                "Best fit for visual learners",
                alternatives,
                StrategySummary.of("headline", List.of()),
                StrategyExplanation.empty(),
                new StrategyRanking(List.of(evaluation)),
                LocalDateTime.of(2026, 7, 1, 10, 0));
    }

    @Test
    void fromCopiesEveryFieldOffStrategyResult() {
        StrategyResult result = sampleResult(List.of(StrategyType.CODE_FIRST));

        PlanningContext context = PlanningContext.from(result);

        assertThat(context.strategyId()).isEqualTo("strategy-1");
        assertThat(context.studentId()).isEqualTo(42L);
        assertThat(context.sessionId()).isEqualTo(7L);
        assertThat(context.diagnosisId()).isEqualTo("diagnosis-1");
        assertThat(context.selectedStrategy()).isEqualTo(StrategyType.VISUAL_LEARNING);
        assertThat(context.strategyConfidenceOverall()).isEqualTo(0.82);
        assertThat(context.strategyReliable()).isTrue();
        assertThat(context.rankingScore()).isEqualTo(0.91);
        assertThat(context.selectionReason()).isEqualTo("Best fit for visual learners");
        assertThat(context.alternativeStrategies()).containsExactly(StrategyType.CODE_FIRST);
        assertThat(context.strategySelectedAt()).isEqualTo(LocalDateTime.of(2026, 7, 1, 10, 0));
    }

    @Test
    void fromRejectsNullResult() {
        assertThatThrownBy(() -> PlanningContext.from(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void nullAlternativesBecomeEmptyList() {
        PlanningContext context = new PlanningContext(
                "strategy-1", 1L, 1L, "diag-1", StrategyType.CODE_FIRST,
                0.5, false, 0.5, "reason", null, LocalDateTime.now());

        assertThat(context.alternativeStrategies()).isEmpty();
        assertThat(context.hasAlternatives()).isFalse();
    }

    @Test
    void hasAlternativesTrueWhenPresent() {
        PlanningContext context = PlanningContext.from(sampleResult(List.of(StrategyType.REVISION)));

        assertThat(context.hasAlternatives()).isTrue();
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        assertThatThrownBy(() -> new PlanningContext(
                null, 1L, 1L, "diag-1", StrategyType.CODE_FIRST, 0.5, true, 0.5, "reason", List.of(), LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new PlanningContext(
                "strategy-1", null, 1L, "diag-1", StrategyType.CODE_FIRST, 0.5, true, 0.5, "reason", List.of(), LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new PlanningContext(
                "strategy-1", 1L, 1L, "diag-1", null, 0.5, true, 0.5, "reason", List.of(), LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);
    }
}
