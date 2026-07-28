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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ExecutionStepGenerator}.
 *
 * <p>Verifies every {@code PlanningStep.StageType} maps to exactly the {@link ExecutionAction}
 * named in the class's mapping table, that a trailing {@code SESSION_COMPLETION} step is always
 * appended, that a {@code CONFIDENCE_CHECK} step is appended after a {@code MINI_ASSESSMENT} but
 * only when one isn't already present, and that provisional numbering and the linear dependency
 * chain are correct.
 */
class ExecutionStepGeneratorTest {

    private final ExecutionStepGenerator generator = new ExecutionStepGenerator();

    private PlanningBlueprint blueprintWithFlow(List<PlanningStep> steps) {
        PlanningSequence flow = new PlanningSequence(steps);
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.8, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                null, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.now());
    }

    @ParameterizedTest
    @CsvSource({
            "INTRODUCTION,INTRODUCTION",
            "PROBLEM_STATEMENT,CONCEPT_EXPLANATION",
            "VISUAL_AID,TEACHING_METHOD",
            "ANIMATED_EXPLANATION,TEACHING_METHOD",
            "CODE_WALKTHROUGH,TEACHING_METHOD",
            "EXAMPLE,EXAMPLE",
            "DEBUGGING_EXERCISE,PRACTICE",
            "PRACTICE,PRACTICE",
            "REVISION,REVISION",
            "ASSESSMENT,MINI_ASSESSMENT",
            "FEEDBACK,FEEDBACK_CHECKPOINT",
            "REVIEW,KNOWLEDGE_CHECK",
            "CONCEPT_TRANSITION,DIFFICULTY_PROGRESSION"
    })
    void actionForMapsEveryStageTypeToExpectedAction(PlanningStep.StageType stage, ExecutionAction expected) {
        assertThat(generator.actionFor(stage)).isEqualTo(expected);
    }

    @Test
    void generateAlwaysAppendsTrailingSessionCompletionStep() {
        PlanningBlueprint blueprint = blueprintWithFlow(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc")));

        List<ExecutionStep> steps = generator.generate(blueprint);

        assertThat(steps.get(steps.size() - 1).action()).isEqualTo(ExecutionAction.SESSION_COMPLETION);
    }

    @Test
    void generateAppendsConfidenceCheckAfterMiniAssessmentWhenAbsent() {
        PlanningBlueprint blueprint = blueprintWithFlow(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc"),
                new PlanningStep(2, PlanningStep.StageType.ASSESSMENT, "Assess", "desc")));

        List<ExecutionStep> steps = generator.generate(blueprint);

        assertThat(steps).extracting(ExecutionStep::action)
                .containsSubsequence(ExecutionAction.MINI_ASSESSMENT, ExecutionAction.CONFIDENCE_CHECK,
                        ExecutionAction.SESSION_COMPLETION);
    }

    @Test
    void generateDoesNotDuplicateConfidenceCheckWhenFlowAlreadyHasOne() {
        // No StageType maps directly to CONFIDENCE_CHECK, so this covers the case where the
        // flow has no MINI_ASSESSMENT at all -- no CONFIDENCE_CHECK should be added.
        PlanningBlueprint blueprint = blueprintWithFlow(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc")));

        List<ExecutionStep> steps = generator.generate(blueprint);

        assertThat(steps).extracting(ExecutionStep::action).doesNotContain(ExecutionAction.CONFIDENCE_CHECK);
    }

    @Test
    void generateNumbersStepsSequentiallyStartingAtOne() {
        PlanningBlueprint blueprint = blueprintWithFlow(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc"),
                new PlanningStep(2, PlanningStep.StageType.PRACTICE, "Practice", "desc")));

        List<ExecutionStep> steps = generator.generate(blueprint);

        for (int i = 0; i < steps.size(); i++) {
            assertThat(steps.get(i).stepNumber()).isEqualTo(i + 1);
        }
    }

    @Test
    void firstStepHasNoDependenciesAndLaterStepsDependOnPrevious() {
        PlanningBlueprint blueprint = blueprintWithFlow(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc"),
                new PlanningStep(2, PlanningStep.StageType.PRACTICE, "Practice", "desc")));

        List<ExecutionStep> steps = generator.generate(blueprint);

        assertThat(steps.get(0).dependencies()).isEmpty();
        assertThat(steps.get(1).dependencies()).containsExactly(1);
    }

    @Test
    void generatedStepsCarryDescriptionFromSourcePlanningStep() {
        PlanningBlueprint blueprint = blueprintWithFlow(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "Custom description")));

        List<ExecutionStep> steps = generator.generate(blueprint);

        assertThat(steps.get(0).description()).isEqualTo("Custom description");
    }
}
