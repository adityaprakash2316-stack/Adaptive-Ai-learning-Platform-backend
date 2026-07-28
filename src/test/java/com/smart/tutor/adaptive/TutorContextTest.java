package com.smart.tutor.adaptive;

import com.smart.tutor.execution.ExecutionAction;
import com.smart.tutor.execution.ExecutionCheckpoint;
import com.smart.tutor.execution.ExecutionConfidence;
import com.smart.tutor.execution.ExecutionExplanation;
import com.smart.tutor.execution.ExecutionPlan;
import com.smart.tutor.execution.ExecutionStage;
import com.smart.tutor.execution.ExecutionStep;
import com.smart.tutor.execution.ExecutionSummary;
import com.smart.tutor.execution.ExecutionValidation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link TutorContext}.
 *
 * <p>Verifies {@link TutorContext#from(ExecutionPlan)} copies every field {@code TutorSession}
 * needs out of an {@link ExecutionPlan} correctly, that {@link TutorContext#stepAt(int)} is a
 * safe zero-based lookup returning {@code null} out of bounds rather than throwing, and that
 * {@link TutorContext#isCheckpoint(int)}/{@link TutorContext#isBlockingCheckpoint(int)} report
 * exactly the step numbers present in {@link ExecutionPlan#checkpoints()} -- mirroring {@code
 * ExecutionContextTest}'s equivalent coverage in Chapter 9F, where one exists.
 */
class TutorContextTest {

    private ExecutionStep step(int number, ExecutionAction action) {
        return new ExecutionStep(number, action, ExecutionStage.of(action), "description " + number,
                "objective " + number, "outcome " + number, 5,
                number == 1 ? List.of() : List.of(number - 1), ExecutionStep.Priority.MEDIUM);
    }

    private ExecutionPlan plan() {
        List<ExecutionStep> steps = List.of(
                step(1, ExecutionAction.INTRODUCTION),
                step(2, ExecutionAction.KNOWLEDGE_CHECK),
                step(3, ExecutionAction.MINI_ASSESSMENT),
                step(4, ExecutionAction.SESSION_COMPLETION));
        List<ExecutionCheckpoint> checkpoints = List.of(
                new ExecutionCheckpoint(2, ExecutionCheckpoint.CheckpointType.KNOWLEDGE_CHECK, "check", false),
                new ExecutionCheckpoint(3, ExecutionCheckpoint.CheckpointType.MINI_ASSESSMENT, "assess", true));
        return new ExecutionPlan(
                "exec-1", "plan-1", 10L, 20L, steps, checkpoints,
                new ExecutionConfidence(0.9, 0.85, 0.8), ExecutionSummary.of("headline", List.of()),
                ExecutionExplanation.of(List.of()), new ExecutionValidation(true, List.of(), 4),
                12, LocalDateTime.of(2026, 7, 1, 9, 0));
    }

    @Test
    void fromCopiesEveryFieldOffExecutionPlan() {
        TutorContext context = TutorContext.from(plan());

        assertThat(context.executionPlanId()).isEqualTo("exec-1");
        assertThat(context.blueprintId()).isEqualTo("plan-1");
        assertThat(context.studentId()).isEqualTo(10L);
        assertThat(context.sessionId()).isEqualTo(20L);
        assertThat(context.totalSteps()).isEqualTo(4);
        assertThat(context.estimatedSessionDurationMinutes()).isEqualTo(12);
        assertThat(context.planGeneratedAt()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 0));
    }

    @Test
    void fromBuildsStructuralStepSnapshotsWithoutExecutionStepLeaking() {
        TutorContext context = TutorContext.from(plan());

        TutorContext.StepSnapshot first = context.stepAt(0);

        assertThat(first.stepNumber()).isEqualTo(1);
        assertThat(first.action()).isEqualTo("INTRODUCTION");
        assertThat(first.stage()).isEqualTo("OPENING");
        assertThat(first.objective()).isEqualTo("objective 1");
    }

    @Test
    void stepAtReturnsNullOutOfBounds() {
        TutorContext context = TutorContext.from(plan());

        assertThat(context.stepAt(-1)).isNull();
        assertThat(context.stepAt(4)).isNull();
    }

    @Test
    void isCheckpointReportsAnyCheckpointStep() {
        TutorContext context = TutorContext.from(plan());

        assertThat(context.isCheckpoint(2)).isTrue();
        assertThat(context.isCheckpoint(3)).isTrue();
        assertThat(context.isCheckpoint(1)).isFalse();
        assertThat(context.isCheckpoint(4)).isFalse();
    }

    @Test
    void isBlockingCheckpointReportsOnlyBlockingCheckpoints() {
        TutorContext context = TutorContext.from(plan());

        assertThat(context.isBlockingCheckpoint(2)).isFalse();
        assertThat(context.isBlockingCheckpoint(3)).isTrue();
    }
}
