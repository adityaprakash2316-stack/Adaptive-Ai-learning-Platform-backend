package com.smart.tutor.conversation;

import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Conversation Factory (Chapter 10B -- Conversation Engine).
 *
 * <p>Assembles the final {@link ConversationResponse} from an already-decided {@link
 * DialogueManager.DialogueDecision} and already-rendered message text -- mirrors {@code
 * TutorFactory}'s role as the one class in its package responsible for final assembly in Chapter
 * 10A. {@link #build} is the single call site that derives {@link ConversationResponse
 * #conversationId()} from a {@code TutorSession}'s {@code tutorSessionId} -- every other class in
 * this package receives an already-built {@link ConversationResponse} rather than constructing
 * one directly.
 *
 * <p>{@code conversationId} is deliberately deterministic ({@code "conv-" + tutorSessionId}) --
 * one conversation per tutor session, matching the brief's HIGH LEVEL ARCHITECTURE diagram, which
 * places exactly one Conversation Engine box beneath one {@code TutorSession} box.
 */
@Component
public class ConversationFactory {

    public ConversationResponse build(ConversationContext context, ConversationMessageType messageType,
                                       String message, String expectedStudentAction, ConversationState newState) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(messageType, "messageType");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(expectedStudentAction, "expectedStudentAction");
        Objects.requireNonNull(newState, "newState");

        String conversationId = "conv-" + context.tutorSessionId();
        int currentTutorStep = context.currentStep() == null ? 0 : context.currentStep().stepNumber();

        return ConversationResponse.of(
                conversationId,
                message,
                messageType,
                newState.phase(),
                currentTutorStep,
                expectedStudentAction,
                context.studentId(),
                context.sessionId());
    }
}
