package com.smart.tutor.adaptive;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Tutor Factory (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Assembles the final {@link TutorResult} from an already-updated {@link TutorSession} and the
 * {@link TutorResponse} {@code AdaptiveTutorEngine} just produced for it -- mirrors {@code
 * ExecutionFactory}'s role as the one class in its package responsible for final assembly, and
 * the one place {@link TutorState}'s zero-based {@link TutorState#currentStepIndex()} is
 * converted to the one-based {@link TutorResult#currentStep()} the brief's OUTPUT section names
 * (matching {@code ExecutionStep#stepNumber()}'s own one-based convention).
 */
@Component
public class TutorFactory {

    public TutorResult build(TutorSession session, TutorResponse response) {
        TutorState state = session.state();
        int totalSteps = session.context().totalSteps();
        double executionProgress = totalSteps == 0 ? 0.0 : state.currentStepIndex() / (double) totalSteps;

        return new TutorResult(
                session.tutorSessionId(),
                state.currentStepIndex() + 1,
                state.status(),
                response,
                executionProgress,
                state.completionPercentage(),
                state.currentObjective(),
                LocalDateTime.now(),
                session.studentId());
    }
}
