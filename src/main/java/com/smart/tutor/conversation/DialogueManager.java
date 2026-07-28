package com.smart.tutor.conversation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Objects;

/**
 * Dialogue Manager (Chapter 10B -- Conversation Engine).
 *
 * <p>"Maintains dialogue flow" (chapter brief's RESPONSIBILITIES section). The only class in this
 * package that chooses a {@link ConversationMessageType} and advances {@link ConversationState}
 * -- a pure, deterministic, stateless function of the *structural* signals already sitting on
 * {@link ConversationContext} (step number, checkpoint flags, {@code TutorStatus}, turn count,
 * whether a student reply is present). It never inspects tutoring content, never scores a
 * student's reply, and never asks whether a step "went well" -- exactly the boundary the brief's
 * IMPORTANT section draws ("Do NOT evaluate student answers... Do NOT perform reasoning... Do NOT
 * perform diagnosis").
 *
 * <p>Every branch below reads only fields Chapter 10A already computed ({@code
 * TutorContext.StepSnapshot}, {@code TutorStatus}, checkpoint booleans) or fields this chapter
 * owns ({@link ConversationState}) -- never a fresh call into Prediction Engine, Reasoning
 * Engine, Learning Diagnosis, Strategy Selection, or Execution Planning.
 */
@Component
public class DialogueManager {

    /**
     * Decides the next {@link ConversationMessageType} and {@code expectedStudentAction} for
     * {@code context}, and advances its {@link ConversationState} to reflect that decision.
     * {@link ConversationManager} is expected to call this exactly once per turn, before
     * rendering any message text.
     */
    public DialogueDecision decide(ConversationContext context) {
        Objects.requireNonNull(context, "context");

        ConversationState state = context.conversationState();
        int stepNumber = context.currentStep() == null ? 0 : context.currentStep().stepNumber();
        boolean isReply = context.studentMessage() != null;

        ConversationMessageType type;
        String expectedAction;

        if (state.turnCount() == 0) {
            type = ConversationMessageType.GREETING;
            expectedAction = "Say hello or ask a question to begin the session.";
        } else if (context.tutorStatus() == TutorStatus.PAUSED) {
            type = ConversationMessageType.TRANSITION;
            expectedAction = "Resume the session when ready.";
        } else if (isTerminalTutorStatus(context.tutorStatus())) {
            type = alreadyClosed(state)
                    ? ConversationMessageType.SESSION_CLOSING
                    : ConversationMessageType.COMPLETION_MESSAGE;
            expectedAction = "No further action needed -- the session has ended.";
        } else if (isReply) {
            type = state.turnCount() % 2 == 0 ? ConversationMessageType.ENCOURAGEMENT : ConversationMessageType.CLARIFICATION;
            expectedAction = "Continue with the next step when ready.";
        } else if (context.blockingCheckpoint()) {
            type = ConversationMessageType.PRACTICE_PROMPT;
            expectedAction = "Complete the practice item for this checkpoint before continuing.";
        } else if (context.checkpoint()) {
            type = ConversationMessageType.FOLLOW_UP_QUESTION;
            expectedAction = "Answer the follow-up question to continue.";
        } else if (stepNumber == 1) {
            type = ConversationMessageType.CONCEPT_INTRODUCTION;
            expectedAction = "Review the introduced concept and continue when ready.";
        } else if (isRevisionStage(context)) {
            type = ConversationMessageType.REVISION_PROMPT;
            expectedAction = "Review the revised material and continue when ready.";
        } else if (state.lastStepNumber() != 0 && stepNumber != state.lastStepNumber()) {
            type = ConversationMessageType.TRANSITION;
            expectedAction = "Move on to the next step when ready.";
        } else {
            type = ConversationMessageType.INSTRUCTION;
            expectedAction = "Follow the instruction and continue when ready.";
        }

        ConversationState nextState = state.withTurn(type, stepNumber);
        return new DialogueDecision(type, expectedAction, nextState);
    }

    private static boolean isTerminalTutorStatus(TutorStatus status) {
        return status == TutorStatus.COMPLETED || status == TutorStatus.CANCELLED;
    }

    private static boolean alreadyClosed(ConversationState state) {
        return state.lastMessageType() == ConversationMessageType.COMPLETION_MESSAGE
                || state.lastMessageType() == ConversationMessageType.SESSION_CLOSING;
    }

    private static boolean isRevisionStage(ConversationContext context) {
        return context.currentStep() != null
                && context.currentStep().stage() != null
                && context.currentStep().stage().toUpperCase(Locale.ROOT).contains("REVIS");
    }

    /**
     * One {@link #decide(ConversationContext)} call's result: the {@link ConversationMessageType}
     * chosen, the {@code expectedStudentAction} text to attach to the eventual {@link
     * ConversationResponse}, and the {@link ConversationState} the conversation now sits in.
     * Bundled the same way {@code AdaptiveTutorEngine.Outcome} bundles a session and result in
     * Chapter 10A -- {@link ConversationManager} needs all three to build the final response.
     */
    public record DialogueDecision(
            ConversationMessageType messageType,
            String expectedStudentAction,
            ConversationState nextState) {

        public DialogueDecision {
            Objects.requireNonNull(messageType, "messageType");
            Objects.requireNonNull(expectedStudentAction, "expectedStudentAction");
            Objects.requireNonNull(nextState, "nextState");
        }
    }
}
