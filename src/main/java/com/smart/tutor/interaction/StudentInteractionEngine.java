package com.smart.tutor.interaction;

import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Student Interaction Engine (Chapter 10D -- Student Interaction Engine).
 *
 * <p>"Coordinates every student interaction" (chapter brief's RESPONSIBILITIES section, and the
 * box directly below the Lesson Delivery Engine in the brief's HIGH LEVEL ARCHITECTURE diagram). A
 * pure, stateless coordinator -- mirrors {@code LessonDeliveryEngine}'s role in Chapter 10C: given
 * an {@link InteractionContext}, it delegates the entire evaluate-and-advance decision to {@link
 * InteractionManager} and holds no state of its own between calls. Persistence, metrics, and audit
 * are {@link InteractionService}'s job, exactly the way {@code LessonDeliveryService} wraps the
 * pure {@code LessonDeliveryEngine} with exactly those same concerns in Chapter 10C.
 *
 * <p>Per the brief's INPUT section, this class -- and everything it calls -- never reaches past
 * {@link InteractionContext} into the Prediction Engine, Reasoning Engine, Learning Diagnosis,
 * Strategy Selection, Execution Planning, Memory, or Knowledge Graph; everything one evaluation
 * needs already lives on the {@link InteractionContext} passed in, which was extracted from a
 * {@code TutorSession}, {@code LessonContent}, {@code ConversationResponse}, and {@code
 * StudentResponse} once, by {@code InteractionContext#from}.
 */
@Component
public class StudentInteractionEngine {

    private final InteractionManager interactionManager;

    public StudentInteractionEngine(InteractionManager interactionManager) {
        this.interactionManager = interactionManager;
    }

    /**
     * Runs one interaction evaluation for {@code context}: asks {@link InteractionManager} to
     * evaluate the student's response and advance {@link InteractionState}. Returns the resulting
     * {@link Outcome} -- the caller ({@link InteractionService}) is responsible for persisting the
     * updated state and the evaluation's history row, and for assembling the final {@link
     * InteractionResult}.
     */
    public Outcome evaluate(InteractionContext context) {
        Objects.requireNonNull(context, "context");

        InteractionManager.InteractionDecision decision = interactionManager.process(context);
        return new Outcome(decision.nextState(), decision.evaluation(), decision.summary());
    }

    /**
     * The triple of values one {@link #evaluate(InteractionContext)} call produces: the {@link
     * InteractionState} to persist, the {@link InteractionEvaluation} to base {@link
     * InteractionResult} on ({@code null} only for a terminal carry-over call with no new
     * response, see {@link InteractionManager}), and the {@link InteractionSummary} describing it.
     * Mirrors {@code LessonDeliveryEngine.Outcome}'s exact shape and reasoning from Chapter 10C.
     */
    public record Outcome(InteractionState state, InteractionEvaluation evaluation, InteractionSummary summary) {

        public Outcome {
            Objects.requireNonNull(state, "state");
            Objects.requireNonNull(summary, "summary");
        }
    }
}
