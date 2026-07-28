package com.smart.tutor.adaptive;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link TutorFactory}.
 *
 * <p>Verifies {@link TutorFactory#build(TutorSession, TutorResponse)} converts {@link
 * TutorState}'s zero-based {@link TutorState#currentStepIndex()} to the one-based {@link
 * TutorResult#currentStep()} the chapter brief's OUTPUT section names, computes {@link
 * TutorResult#executionProgress()} as a {@code [0, 1]} fraction distinct from the {@code [0,
 * 100]} {@link TutorResult#completionPercentage()}, and carries every other OUTPUT field through
 * unchanged -- mirroring {@code ExecutionFactoryTest}'s equivalent field-for-field assembly
 * coverage in Chapter 9F.
 */
class TutorFactoryTest {

    private final TutorFactory factory = new TutorFactory();

    private TutorContext.StepSnapshot step(int number) {
        return new TutorContext.StepSnapshot(
                number, "PRACTICE", "PRACTICE", "description", "objective", "outcome", 5);
    }

    private TutorSession sessionAtStep(int stepIndex, int totalSteps, double completionPercentage, String objective) {
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L,
                List.of(step(1), step(2), step(3), step(4)).subList(0, totalSteps),
                Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = new TutorState(TutorStatus.RUNNING, stepIndex, totalSteps, completionPercentage, objective, LocalDateTime.now());
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(), LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void buildConvertsZeroBasedStepIndexToOneBasedCurrentStep() {
        TutorSession session = sessionAtStep(1, 4, 25.0, "objective");
        TutorResponse response = TutorResponse.forStep("tutor-1", step(2), false, false, TutorStatus.RUNNING);

        TutorResult result = factory.build(session, response);

        assertThat(result.currentStep()).isEqualTo(2);
    }

    @Test
    void buildComputesExecutionProgressAsFractionDistinctFromCompletionPercentage() {
        TutorSession session = sessionAtStep(1, 4, 25.0, "objective");
        TutorResponse response = TutorResponse.forStep("tutor-1", step(2), false, false, TutorStatus.RUNNING);

        TutorResult result = factory.build(session, response);

        assertThat(result.executionProgress()).isEqualTo(0.25);
        assertThat(result.completionPercentage()).isEqualTo(25.0);
    }

    @Test
    void buildCarriesSessionAndResponseFieldsThrough() {
        TutorSession session = sessionAtStep(3, 4, 100.0, "final objective");
        TutorResponse response = TutorResponse.forStep("tutor-1", step(4), false, false, TutorStatus.COMPLETED);

        TutorResult result = factory.build(session, response);

        assertThat(result.tutorSessionId()).isEqualTo("tutor-1");
        assertThat(result.studentId()).isEqualTo(10L);
        assertThat(result.currentState()).isEqualTo(TutorStatus.RUNNING);
        assertThat(result.tutorResponse()).isEqualTo(response);
        assertThat(result.currentObjective()).isEqualTo("final objective");
    }

    @Test
    void buildHandlesZeroTotalStepsWithoutDivideByZero() {
        TutorSession session = sessionAtStep(0, 0, 0.0, null);
        TutorResponse response = TutorResponse.forStep("tutor-1", null, false, false, TutorStatus.CREATED);

        TutorResult result = factory.build(session, response);

        assertThat(result.executionProgress()).isEqualTo(0.0);
    }
}
