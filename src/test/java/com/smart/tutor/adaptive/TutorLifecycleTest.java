package com.smart.tutor.adaptive;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link TutorLifecycle}.
 *
 * <p>Verifies the transition graph {@link TutorLifecycle#buildGraph()} constructs exactly
 * matches the SESSION STATES the chapter brief names, that {@link
 * TutorLifecycle#requireTransition(TutorStatus, TutorStatus)} throws on any illegal hop rather
 * than silently returning it, and that {@link TutorLifecycle#isTerminal(TutorStatus)} identifies
 * exactly {@link TutorStatus#COMPLETED} and {@link TutorStatus#CANCELLED} -- mirroring {@code
 * ExecutionValidationTest}'s role of testing a pure rule in isolation from its stateful applier
 * (covered separately by {@code TutorLifecycleManagerTest}).
 */
class TutorLifecycleTest {

    @ParameterizedTest
    @CsvSource({
            "CREATED, INITIALIZED",
            "CREATED, CANCELLED",
            "INITIALIZED, RUNNING",
            "INITIALIZED, CANCELLED",
            "RUNNING, WAITING_FOR_STUDENT",
            "RUNNING, EVALUATING",
            "RUNNING, PAUSED",
            "RUNNING, COMPLETED",
            "RUNNING, CANCELLED",
            "WAITING_FOR_STUDENT, RUNNING",
            "WAITING_FOR_STUDENT, EVALUATING",
            "WAITING_FOR_STUDENT, PAUSED",
            "WAITING_FOR_STUDENT, CANCELLED",
            "EVALUATING, RUNNING",
            "EVALUATING, WAITING_FOR_STUDENT",
            "EVALUATING, PAUSED",
            "EVALUATING, COMPLETED",
            "EVALUATING, CANCELLED",
            "PAUSED, RUNNING",
            "PAUSED, CANCELLED",
    })
    void canTransitionAllowsEveryLegalHop(TutorStatus from, TutorStatus to) {
        assertThat(TutorLifecycle.canTransition(from, to)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "CREATED, RUNNING",
            "CREATED, COMPLETED",
            "INITIALIZED, PAUSED",
            "INITIALIZED, COMPLETED",
            "PAUSED, WAITING_FOR_STUDENT",
            "PAUSED, EVALUATING",
            "PAUSED, COMPLETED",
            "COMPLETED, RUNNING",
            "COMPLETED, CANCELLED",
            "CANCELLED, RUNNING",
            "CANCELLED, COMPLETED",
    })
    void canTransitionRejectsEveryIllegalHop(TutorStatus from, TutorStatus to) {
        assertThat(TutorLifecycle.canTransition(from, to)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(TutorStatus.class)
    void canTransitionRejectsSameStateNoOp(TutorStatus status) {
        assertThat(TutorLifecycle.canTransition(status, status)).isFalse();
    }

    @Test
    void requireTransitionReturnsTargetWhenLegal() {
        assertThat(TutorLifecycle.requireTransition(TutorStatus.CREATED, TutorStatus.INITIALIZED))
                .isEqualTo(TutorStatus.INITIALIZED);
    }

    @Test
    void requireTransitionThrowsOnIllegalHop() {
        assertThatThrownBy(() -> TutorLifecycle.requireTransition(TutorStatus.COMPLETED, TutorStatus.RUNNING))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("COMPLETED")
                .hasMessageContaining("RUNNING");
    }

    @Test
    void isTerminalIsTrueOnlyForCompletedAndCancelled() {
        assertThat(TutorLifecycle.isTerminal(TutorStatus.COMPLETED)).isTrue();
        assertThat(TutorLifecycle.isTerminal(TutorStatus.CANCELLED)).isTrue();
        assertThat(TutorLifecycle.isTerminal(TutorStatus.CREATED)).isFalse();
        assertThat(TutorLifecycle.isTerminal(TutorStatus.INITIALIZED)).isFalse();
        assertThat(TutorLifecycle.isTerminal(TutorStatus.RUNNING)).isFalse();
        assertThat(TutorLifecycle.isTerminal(TutorStatus.WAITING_FOR_STUDENT)).isFalse();
        assertThat(TutorLifecycle.isTerminal(TutorStatus.EVALUATING)).isFalse();
        assertThat(TutorLifecycle.isTerminal(TutorStatus.PAUSED)).isFalse();
    }

    @Test
    void canTransitionRejectsFromTerminalStates() {
        for (TutorStatus target : TutorStatus.values()) {
            assertThat(TutorLifecycle.canTransition(TutorStatus.COMPLETED, target)).isFalse();
            assertThat(TutorLifecycle.canTransition(TutorStatus.CANCELLED, target)).isFalse();
        }
    }
}
