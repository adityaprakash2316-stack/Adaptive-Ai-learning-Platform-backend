package com.smart.tutor.execution;

import com.smart.tutor.planning.PlanningBlueprint;
import com.smart.tutor.planning.PlanningConfidence;
import com.smart.tutor.planning.PlanningExplanation;
import com.smart.tutor.planning.PlanningProfile;
import com.smart.tutor.planning.PlanningSequence;
import com.smart.tutor.planning.PlanningStep;
import com.smart.tutor.planning.PlanningSummary;
import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ExecutionPlanGenerator}.
 *
 * <p>Verifies the generator is a pure coordinator: it hands the given {@code PlanningBlueprint}
 * to {@link ExecutionStepGenerator}, hands the raw steps to {@link ExecutionSequenceBuilder} for
 * ordering, derives checkpoints from the ordered list, validates the ordered list via {@link
 * ExecutionValidation#validate(List)}, and hands everything to {@link ExecutionFactory} -- with
 * no other interactions. Collaborators are mocked so this test exercises coordination only, not
 * their real logic, mirroring {@code ExecutionPlanningEngineTest} in Chapter 9E.
 */
@ExtendWith(MockitoExtension.class)
class ExecutionPlanGeneratorTest {

    @Mock
    private ExecutionStepGenerator stepGenerator;

    @Mock
    private ExecutionSequenceBuilder sequenceBuilder;

    @Mock
    private ExecutionFactory factory;

    private ExecutionPlanGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new ExecutionPlanGenerator(stepGenerator, sequenceBuilder, factory);
    }

    private PlanningBlueprint sampleBlueprint() {
        PlanningSequence flow = new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Intro", "desc")));
        return new PlanningBlueprint(
                "plan-1", 10L, 20L, "strategy-1", StrategyType.VISUAL_LEARNING,
                new PlanningConfidence(0.8, 0.8, 1.0), flow, PlanningProfile.DifficultyProgression.GENTLE,
                null, null, null, PlanningSummary.of("headline", List.of()),
                PlanningExplanation.of(List.of()), LocalDateTime.now());
    }

    private ExecutionStep step(int number, ExecutionAction action) {
        return new ExecutionStep(number, action, ExecutionStage.of(action), "desc", "objective", "outcome",
                5, List.of(), ExecutionStep.Priority.MEDIUM);
    }

    @Test
    void generateCoordinatesStepGeneratorSequenceBuilderAndFactoryInOrder() {
        PlanningBlueprint blueprint = sampleBlueprint();
        List<ExecutionStep> rawSteps = List.of(step(1, ExecutionAction.INTRODUCTION));
        List<ExecutionStep> orderedSteps = List.of(step(1, ExecutionAction.INTRODUCTION),
                step(2, ExecutionAction.SESSION_COMPLETION));
        List<ExecutionCheckpoint> checkpoints = List.of();
        ExecutionPlan expectedPlan = sampleExecutionPlan();

        when(stepGenerator.generate(blueprint)).thenReturn(rawSteps);
        when(sequenceBuilder.order(rawSteps)).thenReturn(orderedSteps);
        when(sequenceBuilder.checkpoints(orderedSteps)).thenReturn(checkpoints);
        when(factory.build(any(PlanningBlueprint.class), any(), any(), any(ExecutionValidation.class)))
                .thenReturn(expectedPlan);

        ExecutionPlan actual = generator.generate(blueprint);

        assertThat(actual).isEqualTo(expectedPlan);
        verify(stepGenerator).generate(blueprint);
        verify(sequenceBuilder).order(rawSteps);
        verify(sequenceBuilder).checkpoints(orderedSteps);
        verify(factory).build(any(PlanningBlueprint.class), any(), any(), any(ExecutionValidation.class));
        verifyNoMoreInteractions(stepGenerator, sequenceBuilder, factory);
    }

    private ExecutionPlan sampleExecutionPlan() {
        return new ExecutionPlan(
                "exec-1", "plan-1", 10L, 20L, List.of(), List.of(),
                new ExecutionConfidence(0.8, 0.8, 1.0), ExecutionSummary.of("headline", List.of()),
                ExecutionExplanation.of(List.of()), new ExecutionValidation(true, List.of(), 0),
                10, LocalDateTime.now());
    }
}
