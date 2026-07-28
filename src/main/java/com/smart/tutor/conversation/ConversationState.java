package com.smart.tutor.conversation;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Conversation State (Chapter 10B -- Conversation Engine).
 *
 * <p>"Maintains current tutoring state" was {@code TutorState}'s role in Chapter 10A; this is the
 * equivalent immutable snapshot for one conversation -- the value {@link ConversationContext}
 * carries in and {@link DialogueManager} advances on every turn. Distinct from {@link
 * ConversationResponse}: a {@code ConversationResponse} is one message going out to the student,
 * {@code ConversationState} is where the dialogue itself currently stands ({@link #phase()},
 * {@link #turnCount()}, {@link #lastMessageType()}, {@link #lastStepNumber()}) -- the same split
 * {@code TutorState} vs. {@code TutorResponse} drew in Chapter 10A.
 *
 * <p>Immutable, like every domain record in {@code com.smart.tutor.adaptive}: every transition
 * ({@link #withTurn}, {@link #withPhase}) returns a *new* {@code ConversationState} rather than
 * mutating this one. {@code ConversationService} is the component that holds the current, live
 * copy of a given conversation's state and is responsible for replacing it after each turn --
 * mirroring how {@code TutorSessionManager} owns the live {@code TutorSession} map in Chapter 10A.
 */
public record ConversationState(
        ConversationPhase phase,
        int turnCount,
        ConversationResponse.ConversationMessageType lastMessageType,
        int lastStepNumber,
        LocalDateTime updatedAt) {

    public ConversationState {
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (turnCount < 0) {
            throw new IllegalArgumentException("turnCount must be >= 0, got " + turnCount);
        }
        if (lastStepNumber < 0) {
            throw new IllegalArgumentException("lastStepNumber must be >= 0, got " + lastStepNumber);
        }
    }

    /** The zero-turn {@link ConversationPhase#STARTED} state every conversation begins in, before
     * {@link DialogueManager} has produced a first {@link ConversationResponse.ConversationMessageType}. */
    public static ConversationState initial() {
        return new ConversationState(ConversationPhase.STARTED, 0, null, 0, LocalDateTime.now());
    }

    /**
     * Returns a new state advanced by one turn: {@code turnCount} incremented, {@code
     * lastMessageType} and {@code lastStepNumber} updated to the values {@link DialogueManager}
     * just decided on. Moves {@link #phase()} to {@link ConversationPhase#ACTIVE} for every
     * message type except {@link ConversationResponse.ConversationMessageType#SESSION_CLOSING},
     * which moves it to the terminal {@link ConversationPhase#COMPLETED} -- the one message type
     * the brief's SUPPORTED CONVERSATIONS list names as the last word of a session.
     */
    public ConversationState withTurn(ConversationResponse.ConversationMessageType messageType, int stepNumber) {
        Objects.requireNonNull(messageType, "messageType");
        ConversationPhase nextPhase = messageType == ConversationResponse.ConversationMessageType.SESSION_CLOSING
                ? ConversationPhase.COMPLETED
                : ConversationPhase.ACTIVE;
        return new ConversationState(nextPhase, turnCount + 1, messageType, stepNumber, LocalDateTime.now());
    }

    /** Changes only {@link #phase()} -- used when the underlying {@code TutorState} reports
     * {@code PAUSED} without a new dialogue turn having actually been produced yet. */
    public ConversationState withPhase(ConversationPhase newPhase) {
        Objects.requireNonNull(newPhase, "newPhase");
        return new ConversationState(newPhase, turnCount, lastMessageType, lastStepNumber, LocalDateTime.now());
    }

    public boolean isTerminal() {
        return phase == ConversationPhase.COMPLETED;
    }

    /**
     * The lifecycle a conversation moves through -- distinct from {@code TutorStatus} (Chapter
     * 10A), since a conversation can be {@link #PAUSED} while its underlying {@code TutorSession}
     * is itself mid-step, and reaches {@link #COMPLETED} only once a {@link
     * ConversationResponse.ConversationMessageType#SESSION_CLOSING} message has actually been
     * sent, not merely when the tutoring session ends.
     */
    public enum ConversationPhase {
        STARTED,
        ACTIVE,
        PAUSED,
        COMPLETED
    }
}
