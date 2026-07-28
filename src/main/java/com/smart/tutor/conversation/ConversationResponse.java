package com.smart.tutor.conversation;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Conversation Response (Chapter 10B -- Conversation Engine).
 *
 * <p>"The output of this chapter must ONLY generate ConversationResponse" (chapter brief's
 * IMPORTANT section) -- the one and only value {@link ConversationEngine} produces, mirroring how
 * {@code TutorResponse} was Chapter 10A's own single per-turn output. Carries every field the
 * brief's OUTPUT section names, in the order listed there: {@link #conversationId()} (Conversation
 * ID), {@link #message()} (Message), {@link #messageType()} (Message Type), {@link
 * #conversationState()} (Conversation State), {@link #currentTutorStep()} (Current Tutor Step),
 * {@link #expectedStudentAction()} (Expected Student Action), {@link #timestamp()} (Timestamp),
 * {@link #studentId()} (Student ID), and {@link #sessionId()} (Session ID).
 *
 * <p>Deliberately carries no evaluation, score, or correctness signal anywhere -- the brief's
 * IMPORTANT section is explicit that this chapter must never evaluate a student's answer. {@link
 * #message()} is student-facing natural-language text produced by {@link ConversationManager}
 * from a {@link ConversationTemplate}; {@link #currentTutorStep()} is a structural echo of
 * whichever step the underlying {@code TutorSession} is on, the same discipline {@code
 * TutorResponse} itself followed relative to {@code ExecutionStep} in Chapter 10A.
 */
public record ConversationResponse(
        String conversationId,
        String message,
        ConversationMessageType messageType,
        ConversationState.ConversationPhase conversationState,
        int currentTutorStep,
        String expectedStudentAction,
        LocalDateTime timestamp,
        Long studentId,
        Long sessionId) {

    public ConversationResponse {
        Objects.requireNonNull(conversationId, "conversationId");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(messageType, "messageType");
        Objects.requireNonNull(conversationState, "conversationState");
        Objects.requireNonNull(expectedStudentAction, "expectedStudentAction");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(studentId, "studentId");
        if (currentTutorStep < 0) {
            throw new IllegalArgumentException("currentTutorStep must be >= 0, got " + currentTutorStep);
        }
    }

    /** Stamps {@link #timestamp()} at construction time -- the single call site {@link
     * ConversationFactory} uses to assemble the final response every turn produces. */
    public static ConversationResponse of(String conversationId, String message, ConversationMessageType messageType,
                                           ConversationState.ConversationPhase conversationState,
                                           int currentTutorStep, String expectedStudentAction,
                                           Long studentId, Long sessionId) {
        return new ConversationResponse(conversationId, message, messageType, conversationState,
                currentTutorStep, expectedStudentAction, LocalDateTime.now(), studentId, sessionId);
    }

    /**
     * The eleven conversation kinds named verbatim in the brief's SUPPORTED CONVERSATIONS
     * section. Nested here rather than as a top-level file, mirroring {@code
     * ExecutionStep.Priority}'s own nested-enum convention for an enum that only ever appears as
     * one record's field type. {@link DialogueManager} is the only class that decides which of
     * these applies on a given turn; nothing else in this package assigns one directly.
     */
    public enum ConversationMessageType {
        GREETING,
        CONCEPT_INTRODUCTION,
        INSTRUCTION,
        ENCOURAGEMENT,
        CLARIFICATION,
        FOLLOW_UP_QUESTION,
        PRACTICE_PROMPT,
        TRANSITION,
        REVISION_PROMPT,
        COMPLETION_MESSAGE,
        SESSION_CLOSING
    }
}
