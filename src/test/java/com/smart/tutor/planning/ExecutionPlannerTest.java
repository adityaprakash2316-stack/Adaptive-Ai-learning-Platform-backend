package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ExecutionPlanner}.
 *
 * <p>Verifies stage order is preserved with 1-based ordering, that every step gets a
 * non-blank label and description, and that the description text reflects the profile's
 * teaching/example style where the brief's blueprint content calls for it.
 */
class ExecutionPlannerTest {

    private final ExecutionPlanner planner = new ExecutionPlanner();

    private PlanningProfile profile(List<PlanningStep.StageType> stages) {
        return new PlanningProfile(
                StrategyType.VISUAL_LEARNING,
                PlanningProfile.TeachingStyle.VISUAL,
                PlanningProfile.DifficultyProgression.GENTLE,
                PlanningProfile.ExplanationStyle.ANIMATED,
                PlanningProfile.ExampleStyle.SIMPLE,
                stages);
    }

    @Test
    void stepsArePreservedInGivenOrderWithOneBasedPositions() {
        PlanningSequence sequence = planner.plan(profile(List.of(
                PlanningStep.StageType.INTRODUCTION,
                PlanningStep.StageType.PRACTICE,
                PlanningStep.StageType.ASSESSMENT)));

        assertThat(sequence.size()).isEqualTo(3);
        assertThat(sequence.steps().get(0).order()).isEqualTo(1);
        assertThat(sequence.steps().get(1).order()).isEqualTo(2);
        assertThat(sequence.steps().get(2).order()).isEqualTo(3);
        assertThat(sequence.steps().get(0).stage()).isEqualTo(PlanningStep.StageType.INTRODUCTION);
        assertThat(sequence.steps().get(2).stage()).isEqualTo(PlanningStep.StageType.ASSESSMENT);
    }

    @Test
    void everyStepHasANonBlankLabelAndDescription() {
        PlanningSequence sequence = planner.plan(profile(List.of(PlanningStep.StageType.values())));

        assertThat(sequence.steps()).allSatisfy(step -> {
            assertThat(step.label()).isNotBlank();
            assertThat(step.description()).isNotBlank();
        });
    }

    @Test
    void introductionDescriptionMentionsTeachingStyle() {
        PlanningSequence sequence = planner.plan(profile(List.of(PlanningStep.StageType.INTRODUCTION)));

        assertThat(sequence.steps().get(0).description()).contains("VISUAL");
    }

    @Test
    void emptyStageOrderProducesEmptySequence() {
        PlanningSequence sequence = planner.plan(profile(List.of()));

        assertThat(sequence.size()).isZero();
        assertThat(sequence.steps()).isEmpty();
    }
}
