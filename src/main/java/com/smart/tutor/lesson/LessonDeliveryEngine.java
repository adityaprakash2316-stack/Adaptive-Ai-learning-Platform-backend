package com.smart.tutor.lesson;

import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Lesson Delivery Engine (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>"Coordinates lesson delivery" (chapter brief's RESPONSIBILITIES section, and the box
 * directly below the Conversation Engine in the brief's HIGH LEVEL ARCHITECTURE diagram). A
 * pure, stateless coordinator -- mirrors {@code ConversationEngine}'s role in Chapter 10B: given
 * a {@link LessonContext}, it delegates the *decision* of which {@link
 * LessonContent.LessonType} applies to {@link LessonManager} and the *rendering* of the actual
 * {@link LessonModule} to {@link LessonRenderer}, and holds no state of its own between calls.
 * Persistence, metrics, and audit are {@link LessonDeliveryService}'s job, exactly the way {@code
 * ConversationService} wraps the pure {@code ConversationEngine} with exactly those same concerns
 * in Chapter 10B.
 *
 * <p>Per the brief's INPUT section, this class -- and everything it calls -- never reaches past
 * {@link LessonContext} into the Prediction Engine, Reasoning Engine, Learning Diagnosis,
 * Strategy Selection, Execution Planning, Memory, or Knowledge Graph; everything one delivery
 * needs already lives on the {@link LessonContext} passed in, which was extracted from a {@code
 * TutorSession} once, by {@link LessonContext#from}.
 */
@Component
public class LessonDeliveryEngine {

    private final LessonManager lessonManager;
    private final LessonRenderer lessonRenderer;

    public LessonDeliveryEngine(LessonManager lessonManager, LessonRenderer lessonRenderer) {
        this.lessonManager = lessonManager;
        this.lessonRenderer = lessonRenderer;
    }

    /**
     * Runs one lesson delivery for {@code context}: asks {@link LessonManager} which {@link
     * LessonContent.LessonType} applies and what the resulting {@link LessonState} is, then asks
     * {@link LessonRenderer} to render and assemble the {@link LessonContent} describing it.
     * Returns both as an {@link Outcome} -- the caller ({@link LessonDeliveryService}) is
     * responsible for persisting the updated state and the content's history row.
     */
    public Outcome deliver(LessonContext context) {
        Objects.requireNonNull(context, "context");

        LessonManager.LessonDecision decision = lessonManager.decide(context);
        LessonContent content = lessonRenderer.render(context, decision);
        return new Outcome(decision.nextState(), content);
    }

    /**
     * The pair of values one {@link #deliver(LessonContext)} call produces: the {@link
     * LessonState} to persist, and the {@link LessonContent} to return to the caller. Mirrors
     * {@code ConversationEngine.Outcome}'s exact shape and reasoning from Chapter 10B.
     */
    public record Outcome(LessonState state, LessonContent content) {

        public Outcome {
            Objects.requireNonNull(state, "state");
            Objects.requireNonNull(content, "content");
        }
    }
}
