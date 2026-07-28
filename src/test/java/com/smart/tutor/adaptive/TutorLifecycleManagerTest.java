package com.smart.tutor.adaptive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link TutorLifecycleManager}.
 *
 * <p>Verifies {@link TutorLifecycleManager#apply(TutorSession, TutorLifecycleManager.Action)}
 * produces the correct {@link TutorState} for every {@link TutorLifecycleManager.Action}: {@link
 * TutorLifecycleManager.Action#START}'s double hop into {@link TutorStatus#RUNNING} at step
 * index 0, {@link TutorLifecycleManager.Action#PAUSE}/{@link
 * TutorLifecycleManager.Action#RESUME} carrying {@code currentStepIndex} forward unchanged, and
 * {@link TutorLifecycleManager.Action#END} jumping to the last step at 100% completion --
 * complementing {@link TutorLifecycleTest}'s coverage of the underlying transition graph in
 * isolation.
 */
class TutorLifecycleManagerTest {

    private TutorLifecycleManager manager;

    @BeforeEach
    void setUp() {
        manager = new TutorLifecycleManager();
    }

    private TutorContext.StepSnapshot step(int number, String objective) {
        return new TutorContext.StepSnapshot(
                number, "INTRODUCTION", "OPENING", "description", objective, "outcome", 5);
    }

    private TutorContext context() {
        return new TutorContext(
                "exec-1", "plan-1", 10L, 20L,
                List.of(step(1, "obj-1"), step(2, "obj-2"), step(3, "obj-3")),
                Set.of(), Set.of(), 15, LocalDateTime.now());
    }

    private TutorSession sessionInState(TutorStatus status, int currentStepIndex) {
        TutorContext context = context();
        TutorState state = new TutorState(status, currentStepIndex, context.totalSteps(), 0.0, null, LocalDateTime.now());
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(), LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void applyStartMovesCreatedSessionToRunningAtFirstStep() {
        TutorSession session = sessionInState(TutorStatus.CREATED, 0);

        TutorState result = manager.apply(session, TutorLifecycleManager.Action.START);

        assertThat(result.status()).isEqualTo(TutorStatus.RUNNING);
        assertThat(result.currentStepIndex()).isZero();
        assertThat(result.currentObjective()).isEqualTo("obj-1");
    }

    @Test
    void applyPauseKeepsCurrentStepIndex() {
        TutorSession session = sessionInState(TutorStatus.RUNNING, 1);

        TutorState result = manager.apply(session, TutorLifecycleManager.Action.PAUSE);

        assertThat(result.status()).isEqualTo(TutorStatus.PAUSED);
        assertThat(result.currentStepIndex()).isEqualTo(1);
        assertThat(result.currentObjective()).isEqualTo("obj-2");
    }

    @Test
    void applyResumeKeepsCurrentStepIndex() {
        TutorSession session = sessionInState(TutorStatus.PAUSED, 1);

        TutorState result = manager.apply(session, TutorLifecycleManager.Action.RESUME);

        assertThat(result.status()).isEqualTo(TutorStatus.RUNNING);
        assertThat(result.currentStepIndex()).isEqualTo(1);
    }

    @Test
    void applyEndJumpsToLastStepAtFullCompletion() {
        TutorSession session = sessionInState(TutorStatus.RUNNING, 1);

        TutorState result = manager.apply(session, TutorLifecycleManager.Action.END);

        assertThat(result.status()).isEqualTo(TutorStatus.COMPLETED);
        assertThat(result.currentStepIndex()).isEqualTo(2);
        assertThat(result.completionPercentage()).isEqualTo(100.0);
        assertThat(result.currentObjective()).isEqualTo("obj-3");
    }

    @Test
    void applyCancelMarksSessionCancelled() {
        TutorSession session = sessionInState(TutorStatus.RUNNING, 1);

        TutorState result = manager.apply(session, TutorLifecycleManager.Action.CANCEL);

        assertThat(result.status()).isEqualTo(TutorStatus.CANCELLED);
        assertThat(result.currentStepIndex()).isEqualTo(1);
    }

    @Test
    void applyThrowsOnIllegalTransition() {
        TutorSession session = sessionInState(TutorStatus.COMPLETED, 2);

        assertThatThrownBy(() -> manager.apply(session, TutorLifecycleManager.Action.PAUSE))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void stepStateComputesCompletionPercentageProportionally() {
        TutorSession session = sessionInState(TutorStatus.WAITING_FOR_STUDENT, 0);

        TutorState result = manager.apply(session, TutorLifecycleManager.Action.RESUME);

        // 0 of 3 steps -> 0% complete at the resumed step index.
        assertThat(result.completionPercentage()).isEqualTo(0.0);
    }
}
