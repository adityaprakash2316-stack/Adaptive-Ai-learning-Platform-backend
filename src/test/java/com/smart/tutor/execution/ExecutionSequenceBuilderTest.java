package com.smart.tutor.execution;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ExecutionSequenceBuilder}.
 *
 * <p>Verifies {@link ExecutionSequenceBuilder#order(List)} stable-sorts by {@link
 * ExecutionStage} declaration order and renumbers/rewires dependencies to a linear chain
 * against the new numbering, and that {@link ExecutionSequenceBuilder#checkpoints(List)}
 * extracts exactly the checkpoint-worthy steps from the ordered list, in order.
 */
class ExecutionSequenceBuilderTest {

    private final ExecutionSequenceBuilder builder = new ExecutionSequenceBuilder();

    private ExecutionStep step(int number, ExecutionAction action, List<Integer> dependencies) {
        return new ExecutionStep(number, action, ExecutionStage.of(action), "desc", "objective", "outcome",
                5, dependencies, ExecutionStep.Priority.MEDIUM);
    }

    @Test
    void orderSortsStepsByStageDeclarationOrder() {
        // Deliberately out of stage order: PRACTICE (stage PRACTICE) before INTRODUCTION (stage OPENING).
        List<ExecutionStep> unordered = List.of(
                step(1, ExecutionAction.PRACTICE, List.of()),
                step(2, ExecutionAction.INTRODUCTION, List.of()),
                step(3, ExecutionAction.SESSION_COMPLETION, List.of()));

        List<ExecutionStep> ordered = builder.order(unordered);

        assertThat(ordered).extracting(ExecutionStep::action)
                .containsExactly(ExecutionAction.INTRODUCTION, ExecutionAction.PRACTICE, ExecutionAction.SESSION_COMPLETION);
    }

    @Test
    void orderRenumbersStepsSequentiallyStartingAtOne() {
        List<ExecutionStep> unordered = List.of(
                step(5, ExecutionAction.PRACTICE, List.of()),
                step(2, ExecutionAction.INTRODUCTION, List.of()));

        List<ExecutionStep> ordered = builder.order(unordered);

        assertThat(ordered.get(0).stepNumber()).isEqualTo(1);
        assertThat(ordered.get(1).stepNumber()).isEqualTo(2);
    }

    @Test
    void orderRewiresDependenciesToLinearChainAgainstNewNumbering() {
        List<ExecutionStep> unordered = List.of(
                step(5, ExecutionAction.PRACTICE, List.of(99)),
                step(2, ExecutionAction.INTRODUCTION, List.of(1)),
                step(9, ExecutionAction.SESSION_COMPLETION, List.of(2)));

        List<ExecutionStep> ordered = builder.order(unordered);

        assertThat(ordered.get(0).dependencies()).isEmpty();
        assertThat(ordered.get(1).dependencies()).containsExactly(1);
        assertThat(ordered.get(2).dependencies()).containsExactly(2);
    }

    @Test
    void orderPreservesEveryOtherStepFieldUnchanged() {
        List<ExecutionStep> unordered = List.of(step(1, ExecutionAction.INTRODUCTION, List.of()));

        List<ExecutionStep> ordered = builder.order(unordered);

        ExecutionStep result = ordered.get(0);
        assertThat(result.description()).isEqualTo("desc");
        assertThat(result.objective()).isEqualTo("objective");
        assertThat(result.expectedOutcome()).isEqualTo("outcome");
        assertThat(result.estimatedDurationMinutes()).isEqualTo(5);
        assertThat(result.priority()).isEqualTo(ExecutionStep.Priority.MEDIUM);
    }

    @Test
    void checkpointsExtractsOnlyEvaluativeStepsInOrder() {
        List<ExecutionStep> ordered = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of()),
                step(2, ExecutionAction.KNOWLEDGE_CHECK, List.of(1)),
                step(3, ExecutionAction.PRACTICE, List.of(2)),
                step(4, ExecutionAction.MINI_ASSESSMENT, List.of(3)),
                step(5, ExecutionAction.SESSION_COMPLETION, List.of(4)));

        List<ExecutionCheckpoint> checkpoints = builder.checkpoints(ordered);

        assertThat(checkpoints).extracting(ExecutionCheckpoint::stepNumber).containsExactly(2, 4);
        assertThat(checkpoints).extracting(ExecutionCheckpoint::type)
                .containsExactly(ExecutionCheckpoint.CheckpointType.KNOWLEDGE_CHECK,
                        ExecutionCheckpoint.CheckpointType.MINI_ASSESSMENT);
    }

    @Test
    void checkpointsReturnsEmptyListWhenNoEvaluativeSteps() {
        List<ExecutionStep> ordered = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of()),
                step(2, ExecutionAction.SESSION_COMPLETION, List.of(1)));

        assertThat(builder.checkpoints(ordered)).isEmpty();
    }

    @Test
    void orderDoesNotMutateInputList() {
        List<ExecutionStep> mutable = new ArrayList<>();
        mutable.add(step(1, ExecutionAction.SESSION_COMPLETION, List.of()));
        mutable.add(step(2, ExecutionAction.INTRODUCTION, List.of()));

        builder.order(mutable);

        assertThat(mutable.get(0).action()).isEqualTo(ExecutionAction.SESSION_COMPLETION);
    }
}
