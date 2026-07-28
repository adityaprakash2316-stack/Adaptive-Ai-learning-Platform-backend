package com.smart.tutor.execution;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ExecutionValidation}.
 *
 * <p>Verifies each of the four structural checks {@link ExecutionValidation#validate(List)}
 * performs -- non-empty step list, contiguous {@code 1..n} step numbering with no duplicates,
 * every dependency referencing a strictly earlier step, and a trailing {@code
 * SESSION_COMPLETION} step -- independently, plus the fully valid happy path.
 */
class ExecutionValidationTest {

    private ExecutionStep step(int number, ExecutionAction action, List<Integer> dependencies) {
        return new ExecutionStep(number, action, ExecutionStage.of(action), "desc", "objective", "outcome",
                5, dependencies, ExecutionStep.Priority.MEDIUM);
    }

    @Test
    void emptyStepListIsInvalid() {
        ExecutionValidation validation = ExecutionValidation.validate(List.of());

        assertThat(validation.valid()).isFalse();
        assertThat(validation.issues()).isNotEmpty();
        assertThat(validation.stepCount()).isZero();
    }

    @Test
    void wellFormedPlanIsValid() {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of()),
                step(2, ExecutionAction.PRACTICE, List.of(1)),
                step(3, ExecutionAction.SESSION_COMPLETION, List.of(2)));

        ExecutionValidation validation = ExecutionValidation.validate(steps);

        assertThat(validation.valid()).isTrue();
        assertThat(validation.issues()).isEmpty();
        assertThat(validation.stepCount()).isEqualTo(3);
    }

    @Test
    void gapInStepNumberingIsFlagged() {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of()),
                step(3, ExecutionAction.SESSION_COMPLETION, List.of(1)));

        ExecutionValidation validation = ExecutionValidation.validate(steps);

        assertThat(validation.valid()).isFalse();
        assertThat(validation.issues()).anyMatch(issue -> issue.contains("stepNumber"));
    }

    @Test
    void duplicateStepNumberIsFlagged() {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of()),
                step(1, ExecutionAction.SESSION_COMPLETION, List.of()));

        ExecutionValidation validation = ExecutionValidation.validate(steps);

        assertThat(validation.valid()).isFalse();
        assertThat(validation.issues()).anyMatch(issue -> issue.contains("Duplicate stepNumber"));
    }

    @Test
    void dependencyReferencingLaterOrSameStepIsFlaggedAsInvalid() {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of(1)),
                step(2, ExecutionAction.SESSION_COMPLETION, List.of(2)));

        ExecutionValidation validation = ExecutionValidation.validate(steps);

        assertThat(validation.valid()).isFalse();
        assertThat(validation.issues()).anyMatch(issue -> issue.contains("invalid dependency"));
    }

    @Test
    void dependencyBelowOneIsFlaggedAsInvalid() {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of()),
                step(2, ExecutionAction.SESSION_COMPLETION, List.of(0)));

        ExecutionValidation validation = ExecutionValidation.validate(steps);

        assertThat(validation.valid()).isFalse();
        assertThat(validation.issues()).anyMatch(issue -> issue.contains("invalid dependency"));
    }

    @Test
    void missingTrailingSessionCompletionStepIsFlagged() {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION, List.of()),
                step(2, ExecutionAction.PRACTICE, List.of(1)));

        ExecutionValidation validation = ExecutionValidation.validate(steps);

        assertThat(validation.valid()).isFalse();
        assertThat(validation.issues()).anyMatch(issue -> issue.contains("SESSION_COMPLETION"));
    }
}
