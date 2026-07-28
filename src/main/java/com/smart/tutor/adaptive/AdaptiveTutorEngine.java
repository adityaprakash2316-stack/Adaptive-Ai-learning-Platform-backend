package com.smart.tutor.adaptive;

import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Adaptive Tutor Engine (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>"Coordinates the tutoring session" (chapter brief's RESPONSIBILITIES section, and the
 * top box of the brief's HIGH LEVEL ARCHITECTURE diagram, directly below {@code ExecutionPlan}).
 * A pure, stateless coordinator -- mirrors {@code ExecutionPlanGenerator}'s role in Chapter 9F:
 * given a {@link TutorSession} and a requested {@link TutorLifecycleManager.Action}, it produces
 * the next {@link TutorSession} value and the {@link TutorResult} describing it, and holds no
 * state of its own between calls. Persistence, metrics, audit, and event publishing are {@code
 * AdaptiveTutorService}'s job, exactly the way {@code ExecutionPlanService} wraps the pure {@code
 * ExecutionPlanGenerator} with exactly those same concerns.
 *
 * <p>Per the brief's INPUT section, this class never calls the Prediction Engine, Reasoning
 * Engine, Learning Diagnosis, Strategy Selection, Execution Planning, Memory, or Knowledge Graph
 * -- everything it needs already lives on {@link TutorSession#context()}, which was extracted
 * from the source {@code ExecutionPlan} once, at session creation.
 */
@Component
public class AdaptiveTutorEngine {

    private final TutorLifecycleManager lifecycleManager;
    private final TutorFactory factory;

    public AdaptiveTutorEngine(TutorLifecycleManager lifecycleManager, TutorFactory factory) {
        this.lifecycleManager = lifecycleManager;
        this.factory = factory;
    }

    /**
     * Applies {@code action} to {@code session}: computes its next {@link TutorState} via {@link
     * TutorLifecycleManager}, builds the {@link TutorResponse} describing the step that state now
     * points at, attaches both to a new {@link TutorSession}, and assembles the {@link
     * TutorResult} the brief's OUTPUT section describes. Returns both the updated session and the
     * result as an {@link Outcome} -- the caller ({@code AdaptiveTutorService}) is responsible for
     * persisting the updated session back into {@code TutorSessionManager}.
     */
    public Outcome execute(TutorSession session, TutorLifecycleManager.Action action) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(action, "action");

        TutorState newState = lifecycleManager.apply(session, action);
        TutorContext.StepSnapshot step = session.context().stepAt(newState.currentStepIndex());
        boolean checkpoint = step != null && session.context().isCheckpoint(step.stepNumber());
        boolean blocking = step != null && session.context().isBlockingCheckpoint(step.stepNumber());

        TutorResponse response = TutorResponse.forStep(
                session.tutorSessionId(), step, checkpoint, blocking, newState.status());

        TutorSession updatedSession = session.withState(newState, response);
        TutorResult result = factory.build(updatedSession, response);
        return new Outcome(updatedSession, result);
    }

    /**
     * The pair of values one {@link #execute(TutorSession, TutorLifecycleManager.Action)} call
     * produces: the {@link TutorSession} to persist, and the {@link TutorResult} to return to the
     * caller. A small carrier record rather than two separate return values, mirroring how {@code
     * ExecutionPlanGenerator}'s own single return value ({@code ExecutionPlan}) already bundles
     * everything its caller needs -- here two objects are needed instead of one because,
     * unlike {@code ExecutionPlanGenerator}'s one-shot generation, this engine's session state
     * must be handed back to {@code TutorSessionManager} on every call.
     */
    public record Outcome(TutorSession session, TutorResult result) {
    }
}
