package com.smart.tutor.conversation;

import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Conversation Engine (Chapter 10B -- Conversation Engine).
 *
 * <p>"Coordinates every conversation" (chapter brief's RESPONSIBILITIES section, and the top box
 * of the brief's HIGH LEVEL ARCHITECTURE diagram, directly below Adaptive Tutor Core). A pure,
 * stateless coordinator -- mirrors {@code AdaptiveTutorEngine}'s role in Chapter 10A: given a
 * {@link ConversationContext}, it delegates the *decision* of what to say next to {@link
 * DialogueManager} and the *creation* of the response text to {@link ConversationManager}, and
 * holds no state of its own between calls. Persistence, metrics, and audit are {@code
 * ConversationService}'s job, exactly the way {@code AdaptiveTutorService} wraps the pure {@code
 * AdaptiveTutorEngine} with exactly those same concerns in Chapter 10A.
 *
 * <p>Per the brief's INPUT section, this class -- and everything it calls -- never reaches past
 * {@link ConversationContext} into the Prediction Engine, Reasoning Engine, Learning Diagnosis,
 * Strategy Selection, Execution Planning, Memory, or Knowledge Graph; everything a turn needs
 * already lives on the {@link ConversationContext} passed in, which was extracted from a {@code
 * TutorSession} once, by {@link ConversationContext#from}.
 */
@Component
public class ConversationEngine {

    private final DialogueManager dialogueManager;
    private final ConversationManager conversationManager;

    public ConversationEngine(DialogueManager dialogueManager, ConversationManager conversationManager) {
        this.dialogueManager = dialogueManager;
        this.conversationManager = conversationManager;
    }

    /**
     * Runs one conversation turn for {@code context}: asks {@link DialogueManager} what to say
     * next and what the resulting {@link ConversationState} is, then asks {@link
     * ConversationManager} to render and assemble the {@link ConversationResponse} describing it.
     * Returns both as an {@link Outcome} -- the caller ({@code ConversationService}) is
     * responsible for persisting the updated state and the response's history row.
     */
    public Outcome coordinate(ConversationContext context) {
        Objects.requireNonNull(context, "context");

        DialogueManager.DialogueDecision decision = dialogueManager.decide(context);
        ConversationResponse response = conversationManager.create(context, decision);
        return new Outcome(decision.nextState(), response);
    }

    /**
     * The pair of values one {@link #coordinate(ConversationContext)} call produces: the {@link
     * ConversationState} to persist, and the {@link ConversationResponse} to return to the
     * caller. Mirrors {@code AdaptiveTutorEngine.Outcome}'s exact shape and reasoning from
     * Chapter 10A.
     */
    public record Outcome(ConversationState state, ConversationResponse response) {

        public Outcome {
            Objects.requireNonNull(state, "state");
            Objects.requireNonNull(response, "response");
        }
    }
}
