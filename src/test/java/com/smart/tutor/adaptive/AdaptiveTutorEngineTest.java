package com.smart.tutor.adaptive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AdaptiveTutorEngine}.
 *
 * <p>{@link TutorLifecycleManager} and {@link TutorFactory} are mocked -- this test verifies
 * {@link AdaptiveTutorEngine#execute(TutorSession, TutorLifecycleManager.Action)}'s own
 * coordination logic only (deriving the checkpoint/blocking flags off {@link TutorContext} for
 * the state the lifecycle manager returns, building a {@link TutorResponse}, attaching both to a
 * new {@link TutorSession}, and delegating final assembly to {@link TutorFactory}), mirroring how
 * {@code ExecutionPlanGeneratorTest} mocks its own three collaborators to isolate that class's
 * coordination logic in Chapter 9F.
 */
@ExtendWith(MockitoExtension.class)
class AdaptiveTutorEngineTest {

    @Mock
    private TutorLifecycleManager lifecycleManager;

    @Mock
    private TutorFactory factory;

    private AdaptiveTutorEngine engine;

    @BeforeEach
    void setUp() {
        engine = new AdaptiveTutorEngine(lifecycleManager, factory);
    }

    private TutorContext.StepSnapshot step(int number) {
        return new TutorContext.StepSnapshot(
                number, "KNOWLEDGE_CHECK", "ASSESSMENT", "description", "objective", "outcome", 5);
    }

    private TutorSession session() {
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step(1), step(2)),
                Set.of(2), Set.of(2), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(context.totalSteps());
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(), LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void executeAppliesLifecycleAndAttachesResponseToNewSession() {
        TutorSession session = session();
        TutorState newState = new TutorState(TutorStatus.RUNNING, 1, 2, 50.0, "objective", LocalDateTime.now());
        TutorResult expectedResult = new TutorResult(
                "tutor-1", 2, TutorStatus.RUNNING,
                TutorResponse.forStep("tutor-1", step(2), true, true, TutorStatus.RUNNING),
                0.5, 50.0, "objective", LocalDateTime.now(), 10L);

        when(lifecycleManager.apply(session, TutorLifecycleManager.Action.START)).thenReturn(newState);
        when(factory.build(any(TutorSession.class), any(TutorResponse.class))).thenReturn(expectedResult);

        AdaptiveTutorEngine.Outcome outcome = engine.execute(session, TutorLifecycleManager.Action.START);

        assertThat(outcome.result()).isEqualTo(expectedResult);
        assertThat(outcome.session().state()).isEqualTo(newState);
        assertThat(outcome.session().responses()).hasSize(1);

        TutorResponse recordedResponse = outcome.session().latestResponse();
        assertThat(recordedResponse.stepNumber()).isEqualTo(2);
        assertThat(recordedResponse.checkpoint()).isTrue();
        assertThat(recordedResponse.blockingCheckpoint()).isTrue();

        verify(factory).build(outcome.session(), recordedResponse);
    }

    @Test
    void executeHandlesStepIndexPastLastStepWithNeutralResponse() {
        TutorSession session = session();
        TutorState endState = new TutorState(TutorStatus.COMPLETED, 2, 2, 100.0, null, LocalDateTime.now());
        TutorResult expectedResult = new TutorResult(
                "tutor-1", 3, TutorStatus.COMPLETED,
                TutorResponse.forStep("tutor-1", null, false, false, TutorStatus.COMPLETED),
                1.0, 100.0, null, LocalDateTime.now(), 10L);

        when(lifecycleManager.apply(session, TutorLifecycleManager.Action.END)).thenReturn(endState);
        when(factory.build(any(TutorSession.class), any(TutorResponse.class))).thenReturn(expectedResult);

        AdaptiveTutorEngine.Outcome outcome = engine.execute(session, TutorLifecycleManager.Action.END);

        TutorResponse recordedResponse = outcome.session().latestResponse();
        assertThat(recordedResponse.action()).isEqualTo("NONE");
        assertThat(recordedResponse.checkpoint()).isFalse();
        assertThat(recordedResponse.resultingStatus()).isEqualTo(TutorStatus.COMPLETED);
    }
}
