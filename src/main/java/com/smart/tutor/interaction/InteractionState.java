package com.smart.tutor.interaction;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Interaction State (Chapter 10D -- Student Interaction Engine).
 *
 * <p>The immutable snapshot of where interaction processing for one {@code TutorSession}
 * currently stands -- {@link #interactionCount()}, {@link #lastCorrectness()}, {@link
 * #lastInteractionScore()}, and {@link #consecutiveIncorrect()} -- mirroring {@code
 * LessonState}'s exact role from Chapter 10C and {@code ConversationState}'s from Chapter 10B,
 * one layer further down the architecture. Distinct from {@link InteractionResult}: an {@link
 * InteractionResult} is one evaluated response going back to the caller, {@code InteractionState}
 * is where interaction processing itself currently stands for the session.
 *
 * <p>Every transition ({@link #withInteraction}) returns a new {@code InteractionState} rather
 * than mutating this one. {@link InteractionService} holds the current, live copy of a given
 * session's state and is responsible for replacing it after each evaluated response -- mirroring
 * how {@code LessonDeliveryService} owns its own live {@code LessonState} map in Chapter 10C.
 *
 * <p>{@link #consecutiveIncorrect()} exists purely as an observability signal this chapter is
 * allowed to compute for itself, from data it already holds (its own interaction history) --
 * distinct from anything Learning Diagnosis or Strategy Selection might later derive from it.
 * Nothing in this package reads it to change behavior; {@link InteractionAnalyzer} never branches
 * on it. It is carried forward purely so {@link InteractionResult} and, eventually, Chapter 10E
 * (Feedback &amp; Reflection Engine) can see it without a second query.
 */
public record InteractionState(
        InteractionPhase phase,
        int interactionCount,
        InteractionEvaluation.CorrectnessLevel lastCorrectness,
        double lastInteractionScore,
        int consecutiveIncorrect,
        LocalDateTime updatedAt) {

    public InteractionState {
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (interactionCount < 0) {
            throw new IllegalArgumentException("interactionCount must be >= 0, got " + interactionCount);
        }
        if (consecutiveIncorrect < 0) {
            throw new IllegalArgumentException("consecutiveIncorrect must be >= 0, got " + consecutiveIncorrect);
        }
    }

    /** The zero-interaction {@link InteractionPhase#STARTED} state every interaction track
     * begins in, before {@link InteractionManager} has evaluated a first {@link StudentResponse}.
     * {@code lastCorrectness} is {@code null} until the first evaluation completes. */
    public static InteractionState initial() {
        return new InteractionState(InteractionPhase.STARTED, 0, null, 0.0, 0, LocalDateTime.now());
    }

    /**
     * Returns a new state advanced by one evaluated interaction: {@code interactionCount}
     * incremented, {@code lastCorrectness} and {@code lastInteractionScore} updated to the values
     * {@link InteractionAnalyzer} just produced, and {@code consecutiveIncorrect} either reset to
     * zero (on {@code CORRECT}) or incremented (on any other {@link
     * InteractionEvaluation.CorrectnessLevel}). Moves {@link #phase()} to {@link
     * InteractionPhase#ACTIVE}; this chapter never transitions itself to {@link
     * InteractionPhase#COMPLETED} on its own, since only the underlying {@code TutorSession}
     * reaching a terminal {@code TutorStatus} -- observed structurally, never re-derived here --
     * marks an interaction track complete (see {@link InteractionManager}).
     */
    public InteractionState withInteraction(InteractionEvaluation.CorrectnessLevel correctness, double score) {
        Objects.requireNonNull(correctness, "correctness");
        int nextConsecutiveIncorrect =
                correctness == InteractionEvaluation.CorrectnessLevel.CORRECT ? 0 : consecutiveIncorrect + 1;
        return new InteractionState(
                InteractionPhase.ACTIVE, interactionCount + 1, correctness, score, nextConsecutiveIncorrect,
                LocalDateTime.now());
    }

    /** Changes only {@link #phase()} -- used when {@link InteractionManager} observes the
     * underlying {@code TutorSession} has reached a terminal {@code TutorStatus}, without a new
     * response having actually been evaluated on this call. */
    public InteractionState withPhase(InteractionPhase newPhase) {
        Objects.requireNonNull(newPhase, "newPhase");
        return new InteractionState(
                newPhase, interactionCount, lastCorrectness, lastInteractionScore, consecutiveIncorrect,
                LocalDateTime.now());
    }

    public boolean isTerminal() {
        return phase == InteractionPhase.COMPLETED;
    }

    /**
     * The lifecycle interaction processing moves through for one session -- distinct from {@code
     * TutorStatus} (Chapter 10A), {@code ConversationState.ConversationPhase} (Chapter 10B), and
     * {@code LessonState.LessonPhase} (Chapter 10C). Interaction processing has no equivalent of
     * {@code PAUSED}: it either has not started, is actively evaluating responses, or has reached
     * {@link #COMPLETED} once the underlying session itself terminates.
     */
    public enum InteractionPhase {
        STARTED,
        ACTIVE,
        COMPLETED
    }
}
