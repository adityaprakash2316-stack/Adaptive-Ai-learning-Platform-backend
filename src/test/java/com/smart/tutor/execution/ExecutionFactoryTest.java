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

/**
 * Unit tests for {@link ExecutionFactory}.
 *
 * <p>Verifies the assembled {@link ExecutionPlan} carries an {@code executionPlanId} prefixed
 * with {@code "exec-"}, that full stage coverage plus a valid plan yields full confidence, that
 * an invalid plan or partial stage coverage lowers confidence and adds a warning finding, and
 * that the summary highlights and estimated duration are derived correctly from the step list.
 */
class ExecutionFactoryTest {

    private final ExecutionFactory factory = new ExecutionFactory();

    private PlanningBlueprint blueprint() {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.8, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                null, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.now());
    }

    private ExecutionStep step(int number, ExecutionAction action, int durationMinutes) {
        return new ExecutionStep(number, action, ExecutionStage.of(action), "desc", "objective", "outcome",
                durationMinutes, number == 1 ? List.of() : List.of(number - 1), ExecutionStep.Priority.MEDIUM);
    }

    /** One step per {@link ExecutionStage} constant, covering full stage coverage. */
    private List<ExecutionStep> fullCoverageSteps() {
        return List.of(
                step(1, ExecutionAction.INTRODUCTION, 3),        // OPENING
                step(2, ExecutionAction.EXAMPLE, 5),              // INSTRUCTION
                step(3, ExecutionAction.PRACTICE, 10),            // PRACTICE
                step(4, ExecutionAction.MINI_ASSESSMENT, 8),      // ASSESSMENT
                step(5, ExecutionAction.SESSION_COMPLETION, 2));  // CLOSING
    }

    @Test
    void buildAssignsExecutionPlanIdWithExpectedPrefix() {
        List<ExecutionStep> steps = fullCoverageSteps();
        ExecutionValidation validation = ExecutionValidation.validate(steps);

        ExecutionPlan plan = factory.build(blueprint(), steps, List.of(), validation);

        assertThat(plan.executionPlanId()).startsWith("exec-");
        assertThat(plan.blueprintId()).isEqualTo("plan-1");
        assertThat(plan.studentId()).isEqualTo(10L);
        assertThat(plan.sessionId()).isEqualTo(20L);
    }

    @Test
    void fullStageCoverageAndValidPlanYieldFullConfidence() {
        List<ExecutionStep> steps = fullCoverageSteps();
        ExecutionValidation validation = ExecutionValidation.validate(steps);

        ExecutionPlan plan = factory.build(blueprint(), steps, List.of(), validation);

        assertThat(plan.confidence().stageCoverage()).isEqualTo(1.0);
        assertThat(plan.confidence().overall()).isEqualTo(1.0);
        assertThat(plan.confidence().isReliable()).isTrue();
    }

    @Test
    void invalidPlanLowersConfidenceAndAddsWarningFinding() {
        List<ExecutionStep> steps = fullCoverageSteps();
        ExecutionValidation invalidValidation = new ExecutionValidation(false, List.of("some issue"), steps.size());

        ExecutionPlan plan = factory.build(blueprint(), steps, List.of(), invalidValidation);

        assertThat(plan.confidence().overall()).isLessThan(1.0);
        assertThat(plan.explanation().findings())
                .anyMatch(reason -> reason.code().equals("EXECUTION_PLAN_VALIDATION_FAILED"));
    }

    @Test
    void partialStageCoverageAddsWarningFinding() {
        List<ExecutionStep> steps = List.of(step(1, ExecutionAction.INTRODUCTION, 3));
        ExecutionValidation validation = new ExecutionValidation(true, List.of(), 1);

        ExecutionPlan plan = factory.build(blueprint(), steps, List.of(), validation);

        assertThat(plan.confidence().stageCoverage()).isLessThan(1.0);
        assertThat(plan.explanation().findings())
                .anyMatch(reason -> reason.code().equals("EXECUTION_PLAN_LOW_STAGE_COVERAGE"));
    }

    @Test
    void estimatedSessionDurationIsSumOfStepDurations() {
        List<ExecutionStep> steps = fullCoverageSteps();
        ExecutionValidation validation = ExecutionValidation.validate(steps);

        ExecutionPlan plan = factory.build(blueprint(), steps, List.of(), validation);

        assertThat(plan.estimatedSessionDurationMinutes()).isEqualTo(3 + 5 + 10 + 8 + 2);
    }

    @Test
    void summaryHighlightsReflectStepCheckpointDurationAndCoverage() {
        List<ExecutionStep> steps = fullCoverageSteps();
        ExecutionValidation validation = ExecutionValidation.validate(steps);
        List<ExecutionCheckpoint> checkpoints = List.of(
                new ExecutionCheckpoint(4, ExecutionCheckpoint.CheckpointType.MINI_ASSESSMENT, "desc", true));

        ExecutionPlan plan = factory.build(blueprint(), steps, checkpoints, validation);

        assertThat(plan.summary().highlights())
                .anyMatch(h -> h.contains("Total steps: 5"))
                .anyMatch(h -> h.contains("Checkpoints: 1"))
                .anyMatch(h -> h.contains("Estimated duration: 28 minutes"))
                .anyMatch(h -> h.contains("Stage coverage: 100%"));
        assertThat(plan.summary().headline()).contains("10").contains("5-step");
    }

    @Test
    void alwaysIncludesInfoFindingForPlanCreation() {
        List<ExecutionStep> steps = fullCoverageSteps();
        ExecutionValidation validation = ExecutionValidation.validate(steps);

        ExecutionPlan plan = factory.build(blueprint(), steps, List.of(), validation);

        assertThat(plan.explanation().findings())
                .anyMatch(reason -> reason.code().equals("EXECUTION_PLAN_CREATED"));
    }
}
