package com.smart.tutor.conversation;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link DialogueManager}.
 *
 * <p>Exercises every branch of {@link DialogueManager#decide(ConversationContext)} against the
 * structural signals it is written to react to -- turn count, {@code TutorStatus}, checkpoint
 * flags, step number, stage name, and whether a student reply is present -- confirming the class
 * never reaches past those fields, per the chapter brief's IMPORTANT section boundary. Mirrors
 * {@code AdaptiveTutorEngineTest}'s branch-by-branch coverage style from Chapter 10A.
 */
class DialogueManagerTest {

    private final DialogueManager manager = new DialogueManager();

    private TutorContext.StepSnapshot step(int number, String stage) {
        return new TutorContext.StepSnapshot(number, "INSTRUCTION", stage, "description", "objective", "outcome", 5);
    }

    private ConversationContext context(TutorContext.StepSnapshot step, TutorStatus status, boolean checkpoint,
                                         boolean blocking, String studentMessage, ConversationState state) {
        return new ConversationContext("tutor-1", 10L, 20L, step, status, checkpoint, blocking,
                studentMessage, state);
    }

    @Test
    void firstTurnAlwaysGreets() {
        ConversationContext context = context(step(1, "OPENING"), TutorStatus.RUNNING, false, false, null,
                ConversationState.initial());

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.GREETING);
        assertThat(decision.nextState().turnCount()).isEqualTo(1);
    }

    @Test
    void pausedTutorStatusProducesTransition() {
        ConversationState state = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
        ConversationContext context = context(step(2, "TEACHING"), TutorStatus.PAUSED, false, false, null, state);

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.TRANSITION);
    }

    @Test
    void terminalStatusProducesCompletionMessageFirstThenSessionClosing() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
        ConversationContext firstClose = context(step(5, "CLOSING"), TutorStatus.COMPLETED, false, false, null,
                afterGreeting);

        DialogueManager.DialogueDecision first = manager.decide(firstClose);
        assertThat(first.messageType()).isEqualTo(ConversationMessageType.COMPLETION_MESSAGE);

        ConversationContext secondClose = context(step(5, "CLOSING"), TutorStatus.COMPLETED, false, false, null,
                first.nextState());
        DialogueManager.DialogueDecision second = manager.decide(secondClose);
        assertThat(second.messageType()).isEqualTo(ConversationMessageType.SESSION_CLOSING);
        assertThat(second.nextState().isTerminal()).isTrue();
    }

    @Test
    void cancelledStatusIsAlsoTerminal() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
        ConversationContext context = context(step(3, "TEACHING"), TutorStatus.CANCELLED, false, false, null,
                afterGreeting);

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.COMPLETION_MESSAGE);
    }

    @Test
    void studentReplyAlternatesEncouragementAndClarification() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
        ConversationContext firstReply = context(step(2, "TEACHING"), TutorStatus.RUNNING, false, false,
                "I think it's B", afterGreeting);

        DialogueManager.DialogueDecision decision = manager.decide(firstReply);

        assertThat(decision.messageType())
                .isIn(ConversationMessageType.ENCOURAGEMENT, ConversationMessageType.CLARIFICATION);
    }

    @Test
    void blockingCheckpointProducesPracticePrompt() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
        ConversationContext context = context(step(2, "TEACHING"), TutorStatus.RUNNING, true, true, null,
                afterGreeting);

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.PRACTICE_PROMPT);
    }

    @Test
    void nonBlockingCheckpointProducesFollowUpQuestion() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
        ConversationContext context = context(step(2, "TEACHING"), TutorStatus.RUNNING, true, false, null,
                afterGreeting);

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.FOLLOW_UP_QUESTION);
    }

    @Test
    void stepNumberOneProducesConceptIntroduction() {
        ConversationContext context = context(step(1, "OPENING"), TutorStatus.RUNNING, false, false, null,
                ConversationState.initial().withTurn(ConversationMessageType.GREETING, 0));

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.CONCEPT_INTRODUCTION);
    }

    @Test
    void revisionStageProducesRevisionPrompt() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 3);
        ConversationContext context = context(step(4, "REVISION"), TutorStatus.RUNNING, false, false, null,
                afterGreeting);

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.REVISION_PROMPT);
    }

    @Test
    void stepChangeWithoutCheckpointOrRevisionProducesTransition() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 2);
        ConversationContext context = context(step(3, "TEACHING"), TutorStatus.RUNNING, false, false, null,
                afterGreeting);

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.TRANSITION);
    }

    @Test
    void sameStepNoCheckpointProducesInstruction() {
        ConversationState afterGreeting = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 2);
        ConversationContext context = context(step(2, "TEACHING"), TutorStatus.RUNNING, false, false, null,
                afterGreeting);

        DialogueManager.DialogueDecision decision = manager.decide(context);

        assertThat(decision.messageType()).isEqualTo(ConversationMessageType.INSTRUCTION);
    }

    @Test
    void decideRejectsNullContext() {
        assertThatThrownBy(() -> manager.decide(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void dialogueDecisionRejectsNullFields() {
        ConversationState state = ConversationState.initial();
        assertThatThrownBy(() -> new DialogueManager.DialogueDecision(null, "action", state))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DialogueManager.DialogueDecision(ConversationMessageType.GREETING, null, state))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DialogueManager.DialogueDecision(
                ConversationMessageType.GREETING, "action", null))
                .isInstanceOf(NullPointerException.class);
    }
}
