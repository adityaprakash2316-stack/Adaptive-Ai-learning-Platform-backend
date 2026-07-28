package com.smart.tutor.controller;

import com.smart.tutor.adaptive.TutorContext;
import com.smart.tutor.adaptive.TutorSession;
import com.smart.tutor.adaptive.TutorSessionService;
import com.smart.tutor.adaptive.TutorState;
import com.smart.tutor.conversation.ConversationMapper;
import com.smart.tutor.conversation.ConversationMetrics;
import com.smart.tutor.conversation.ConversationRequest;
import com.smart.tutor.conversation.ConversationResponse;
import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import com.smart.tutor.conversation.ConversationService;
import com.smart.tutor.conversation.ConversationState;
import com.smart.tutor.conversation.ConversationStatistics;
import com.smart.tutor.conversation.dto.ConversationDTO;
import com.smart.tutor.conversation.dto.ConversationReplyRequest;
import com.smart.tutor.conversation.dto.ConversationSendRequest;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ConversationController}.
 *
 * <p>Every collaborator is mocked -- this test verifies request/response wiring and delegation
 * only, mirroring the unit-test half of {@code TutorControllerTest} from Chapter 10A (the {@code
 * ConversationControllerIT} counterpart in this batch exercises the same endpoints through a real
 * {@code MockMvc} request/JSON round trip instead).
 */
@ExtendWith(MockitoExtension.class)
class ConversationControllerTest {

    @Mock
    private ConversationService conversationService;

    @Mock
    private ConversationMapper mapper;

    @Mock
    private TutorSessionService tutorSessionService;

    private ConversationController controller;

    @BeforeEach
    void setUp() {
        controller = new ConversationController(conversationService, mapper, tutorSessionService);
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

    private ConversationResponse response() {
        return ConversationResponse.of("conv-tutor-1", "Hi!", ConversationMessageType.GREETING,
                ConversationState.ConversationPhase.ACTIVE, 1, "Say hello.", 10L, 20L);
    }

    private ConversationDTO dto() {
        return new ConversationDTO("conv-tutor-1", 10L, 20L, "Hi!", "GREETING", "ACTIVE", 1,
                "Say hello.", LocalDateTime.now());
    }

    @Test
    void sendResolvesSessionAndDelegatesToConversationService() {
        TutorSession session = session();
        ConversationResponse response = response();
        ConversationDTO dto = dto();
        when(tutorSessionService.current("tutor-1")).thenReturn(session);
        when(conversationService.send(session)).thenReturn(response);
        when(mapper.toDto(response)).thenReturn(dto);

        var result = controller.send(new ConversationSendRequest("tutor-1"));

        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody()).isEqualTo(dto);
        verify(conversationService).send(session);
    }

    @Test
    void replyBuildsDomainRequestFromResolvedSessionAndDelegates() {
        TutorSession session = session();
        ConversationResponse response = response();
        ConversationDTO dto = dto();
        when(tutorSessionService.current("tutor-1")).thenReturn(session);
        when(conversationService.reply(any(TutorSession.class), any(ConversationRequest.class)))
                .thenReturn(response);
        when(mapper.toDto(response)).thenReturn(dto);

        var result = controller.reply(new ConversationReplyRequest("tutor-1", "I think it's B"));

        assertThat(result.getBody()).isEqualTo(dto);

        ArgumentCaptor<ConversationRequest> captor = ArgumentCaptor.forClass(ConversationRequest.class);
        verify(conversationService).reply(org.mockito.ArgumentMatchers.eq(session), captor.capture());
        assertThat(captor.getValue().tutorSessionId()).isEqualTo("tutor-1");
        assertThat(captor.getValue().studentId()).isEqualTo(10L);
        assertThat(captor.getValue().sessionId()).isEqualTo(20L);
        assertThat(captor.getValue().studentMessage()).isEqualTo("I think it's B");
    }

    @Test
    void historyDelegatesToConversationServiceHistoryForStudent() {
        when(conversationService.historyForStudent(10L)).thenReturn(List.of(new ConversationHistory()));

        var result = controller.history(10L);

        assertThat(result.getBody()).hasSize(1);
        verify(conversationService).historyForStudent(10L);
    }

    @Test
    void metricsDelegatesToConversationServiceMetricsSnapshot() {
        ConversationMetrics.ConversationMetricsSnapshot snapshot =
                new ConversationMetrics.ConversationMetricsSnapshot(1, 2, 0, 0.0);
        when(conversationService.metricsSnapshot()).thenReturn(snapshot);

        var result = controller.metrics();

        assertThat(result.getBody()).isSameAs(snapshot);
    }

    @Test
    void statisticsDelegatesToConversationServiceStatistics() {
        ConversationStatistics statistics = new ConversationStatistics(0, 0.0, Map.of());
        when(conversationService.statistics()).thenReturn(statistics);

        var result = controller.statistics();

        assertThat(result.getBody()).isSameAs(statistics);
    }
}
