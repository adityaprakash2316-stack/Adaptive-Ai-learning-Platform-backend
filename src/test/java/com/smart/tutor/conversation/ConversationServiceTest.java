package com.smart.tutor.conversation;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import com.smart.tutor.model.ConversationHistory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ConversationService}.
 *
 * <p>Verifies the live-state bookkeeping {@link ConversationService} performs around {@link
 * ConversationEngine#coordinate(ConversationContext)}: seeding a fresh {@link
 * ConversationState#initial()} for a never-before-seen {@code tutorSessionId}, persisting the
 * engine's returned state back into its own map, recording a {@code ConversationHistoryService}
 * row on every turn, and updating {@link ConversationMetrics} only at the correct moments (started
 * only on turn one, completed only when the resulting state is terminal) -- mirroring {@code
 * AdaptiveTutorServiceTest}'s orchestration-focused coverage from Chapter 10A. Every collaborator
 * is mocked.
 */
@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {

    @Mock
    private ConversationEngine engine;

    @Mock
    private ConversationHistoryService historyService;

    @Mock
    private ConversationMetrics metrics;

    private ConversationService service;

    @BeforeEach
    void setUp() {
        service = new ConversationService(engine, historyService, metrics);
    }

    private TutorSession session() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "INTRODUCTION", "OPENING", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = TutorState.initial(1);
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.now(), LocalDateTime.now());
    }

    private ConversationResponse response(ConversationState.ConversationPhase phase) {
        return ConversationResponse.of("conv-tutor-1", "Hi!", ConversationMessageType.GREETING, phase,
                1, "Say hello.", 10L, 20L);
    }

    @Test
    void sendSeedsFreshStateAndRecordsStartedOnFirstTurn() {
        ConversationEngine.Outcome outcome = new ConversationEngine.Outcome(
                ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1),
                response(ConversationState.ConversationPhase.ACTIVE));
        when(engine.coordinate(any(ConversationContext.class))).thenReturn(outcome);

        ConversationResponse result = service.send(session());

        assertThat(result).isEqualTo(outcome.response());
        verify(metrics).recordConversationStarted();
        verify(metrics).recordMessageGenerated();
        verify(metrics, never()).recordConversationCompleted(anyInt());
        verify(historyService).record("tutor-1", outcome.response(), outcome.state());
    }

    @Test
    void secondTurnOnSameSessionDoesNotRecordStartedAgain() {
        ConversationEngine.Outcome firstOutcome = new ConversationEngine.Outcome(
                ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1),
                response(ConversationState.ConversationPhase.ACTIVE));
        ConversationEngine.Outcome secondOutcome = new ConversationEngine.Outcome(
                firstOutcome.state().withTurn(ConversationMessageType.INSTRUCTION, 1),
                response(ConversationState.ConversationPhase.ACTIVE));
        when(engine.coordinate(any(ConversationContext.class))).thenReturn(firstOutcome, secondOutcome);

        TutorSession session = session();
        service.send(session);
        service.send(session);

        verify(metrics, times(1)).recordConversationStarted();
        verify(metrics, times(2)).recordMessageGenerated();
    }

    @Test
    void terminalOutcomeRecordsCompletedWithTurnCount() {
        ConversationState terminalState = ConversationState.initial()
                .withTurn(ConversationMessageType.GREETING, 1)
                .withTurn(ConversationMessageType.SESSION_CLOSING, 1);
        ConversationEngine.Outcome outcome = new ConversationEngine.Outcome(
                terminalState, response(ConversationState.ConversationPhase.COMPLETED));
        when(engine.coordinate(any(ConversationContext.class))).thenReturn(outcome);

        service.send(session());

        verify(metrics).recordConversationCompleted(terminalState.turnCount());
    }

    @Test
    void replyPassesStudentMessageOntoContext() {
        ConversationEngine.Outcome outcome = new ConversationEngine.Outcome(
                ConversationState.initial().withTurn(ConversationMessageType.CLARIFICATION, 1),
                response(ConversationState.ConversationPhase.ACTIVE));
        when(engine.coordinate(any(ConversationContext.class))).thenReturn(outcome);

        TutorSession session = session();
        ConversationRequest request = ConversationRequest.forReply("tutor-1", 10L, 20L, "I think it's B");
        service.reply(session, request);

        ArgumentCaptor<ConversationContext> captor = ArgumentCaptor.forClass(ConversationContext.class);
        verify(engine).coordinate(captor.capture());
        assertThat(captor.getValue().studentMessage()).isEqualTo("I think it's B");
    }

    @Test
    void historyForStudentDelegatesToHistoryService() {
        when(historyService.forStudent(10L)).thenReturn(List.of(new ConversationHistory()));

        assertThat(service.historyForStudent(10L)).hasSize(1);
    }

    @Test
    void metricsSnapshotDelegatesToMetrics() {
        ConversationMetrics.ConversationMetricsSnapshot snapshot =
                new ConversationMetrics.ConversationMetricsSnapshot(1, 2, 0, 0.0);
        when(metrics.snapshot()).thenReturn(snapshot);

        assertThat(service.metricsSnapshot()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToHistoryService() {
        ConversationStatistics statistics = new ConversationStatistics(0, 0.0, Map.of());
        when(historyService.statistics()).thenReturn(statistics);

        assertThat(service.statistics()).isSameAs(statistics);
    }
}
