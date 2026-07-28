package com.smart.tutor.conversation;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import com.smart.tutor.conversation.DialogueManager.DialogueDecision;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ConversationEngine}.
 *
 * <p>Verifies {@link ConversationEngine#coordinate(ConversationContext)} delegates the *decision*
 * of what to say next to {@link DialogueManager} and the *rendering* of the response to {@link
 * ConversationManager}, in that order, and bundles both results into an {@link
 * ConversationEngine.Outcome} unchanged -- mirroring {@code AdaptiveTutorEngineTest}'s shape from
 * Chapter 10A. Every collaborator is mocked, since this class is a pure, stateless coordinator
 * with no logic of its own to verify beyond the delegation itself.
 */
@ExtendWith(MockitoExtension.class)
class ConversationEngineTest {

    @Mock
    private DialogueManager dialogueManager;

    @Mock
    private ConversationManager conversationManager;

    private ConversationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new ConversationEngine(dialogueManager, conversationManager);
    }

    private ConversationContext sampleContext() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "INTRODUCTION", "OPENING", "description", "objective", "outcome", 5);
        return new ConversationContext(
                "tutor-1", 10L, 20L, step, TutorStatus.RUNNING, false, false, null,
                ConversationState.initial());
    }

    private ConversationResponse sampleResponse(ConversationState state) {
        return ConversationResponse.of(
                "conv-tutor-1", "Hello!", ConversationMessageType.GREETING, state.phase(),
                1, "Say hello to begin.", 10L, 20L);
    }

    @Test
    void coordinateDelegatesToDialogueManagerThenConversationManager() {
        ConversationContext context = sampleContext();
        ConversationState nextState = ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
        DialogueDecision decision = new DialogueDecision(
                ConversationMessageType.GREETING, "Say hello to begin.", nextState);
        ConversationResponse response = sampleResponse(nextState);

        when(dialogueManager.decide(context)).thenReturn(decision);
        when(conversationManager.create(context, decision)).thenReturn(response);

        ConversationEngine.Outcome outcome = engine.coordinate(context);

        assertThat(outcome.state()).isEqualTo(nextState);
        assertThat(outcome.response()).isEqualTo(response);
        verify(dialogueManager).decide(context);
        verify(conversationManager).create(context, decision);
    }

    @Test
    void coordinateRejectsNullContext() {
        assertThatThrownBy(() -> engine.coordinate(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullState() {
        ConversationResponse response = sampleResponse(ConversationState.initial());
        assertThatThrownBy(() -> new ConversationEngine.Outcome(null, response))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void outcomeRejectsNullResponse() {
        assertThatThrownBy(() -> new ConversationEngine.Outcome(ConversationState.initial(), null))
                .isInstanceOf(NullPointerException.class);
    }
}
