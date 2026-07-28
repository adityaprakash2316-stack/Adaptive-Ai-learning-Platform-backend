package com.smart.tutor.execution;

import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningConfidence;
import com.smart.tutor.planning.PlanningExplanation;
import com.smart.tutor.planning.PlanningProfile;
import com.smart.tutor.planning.PlanningSequence;
import com.smart.tutor.planning.PlanningStep;
import com.smart.tutor.planning.PlanningSummary;
import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link ExecutionContext}.
 *
 * <p>Verifies {@link ExecutionContext#from(PlanningBlueprint)} is a faithful, one-shot copy of
 * the fields this chapter is allowed to read from {@code PlanningBlueprint} (see the brief's
 * INPUT section), and that the record's own invariants (non-null required fields) hold.
 */
class ExecutionContextTest {

    private PlanningBlueprint blueprint(Integer practicePosition, Integer assessmentPosition, Integer revisionPosition) {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Introduce Concept", "desc"),
                new PlanningStep(2, PlanningStep.StageType.PRACTICE, "Practice", "desc"),
                new PlanningStep(3, PlanningStep.StageType.ASSESSMENT, "Assessment", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.85, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                practicePosition, assessmentPosition, revisionPosition, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.of(2026, 7, 1, 9, 0));
    }

    @Test
    void fromCopiesEveryFieldOffPlanningBlueprint() {
        PlanningBlueprint blueprint = blueprint(2, 3, null);

        ExecutionContext context = ExecutionContext.from(blueprint);

        assertThat(context.blueprintId()).isEqualTo("plan-1");
        assertThat(context.studentId()).isEqualTo(10L);
        assertThat(context.sessionId()).isEqualTo(20L);
        assertThat(context.strategyId()).isEqualTo("strategy-1");
        assertThat(context.selectedStrategy()).isEqualTo(StrategyType.VISUAL_LEARNING);
        assertThat(context.planningConfidenceOverall()).isEqualTo(0.8);
        assertThat(context.planningReliable()).isTrue();
        assertThat(context.sequenceCompleteness()).isEqualTo(1.0);
        assertThat(context.difficultyProgression()).isEqualTo(PlanningProfile.DifficultyProgression.GENTLE);
        assertThat(context.stepCount()).isEqualTo(3);
        assertThat(context.practicePosition()).isEqualTo(2);
        assertThat(context.assessmentPosition()).isEqualTo(3);
        assertThat(context.revisionPosition()).isNull();
        assertThat(context.blueprintCreatedAt()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 0));
    }

    @Test
    void fromRejectsNullBlueprint() {
        assertThatThrownBy(() -> ExecutionContext.from(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void hasRevisionStageFalseWhenRevisionPositionNull() {
        ExecutionContext context = ExecutionContext.from(blueprint(2, 3, null));

        assertThat(context.hasRevisionStage()).isFalse();
    }

    @Test
    void hasRevisionStageTrueWhenRevisionPositionPresent() {
        ExecutionContext context = ExecutionContext.from(blueprint(2, 3, 4));

        assertThat(context.hasRevisionStage()).isTrue();
    }

    @Test
    void constructorRejectsNullRequiredFields() {
        assertThatThrownBy(() -> new ExecutionContext(
                null, 1L, 1L, "strategy-1", StrategyType.CODE_FIRST, 0.5, true, 0.5,
                PlanningProfile.DifficultyProgression.STANDARD, 1, null, null, null, LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new ExecutionContext(
                "plan-1", null, 1L, "strategy-1", StrategyType.CODE_FIRST, 0.5, true, 0.5,
                PlanningProfile.DifficultyProgression.STANDARD, 1, null, null, null, LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new ExecutionContext(
                "plan-1", 1L, 1L, "strategy-1", null, 0.5, true, 0.5,
                PlanningProfile.DifficultyProgression.STANDARD, 1, null, null, null, LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new ExecutionContext(
                "plan-1", 1L, 1L, "strategy-1", StrategyType.CODE_FIRST, 0.5, true, 0.5,
                null, 1, null, null, null, LocalDateTime.now()))
                .isInstanceOf(NullPointerException.class);
    }
}
