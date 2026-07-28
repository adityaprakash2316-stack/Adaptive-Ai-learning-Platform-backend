package com.smart.tutor.conversation;

import com.smart.tutor.conversation.ConversationResponse.ConversationMessageType;
import com.smart.tutor.model.ConversationHistory;
import com.smart.tutor.repository.ConversationHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ConversationHistoryService}.
 *
 * <p>Verifies {@link ConversationHistoryService#record} maps every {@link ConversationResponse}/
 * {@link ConversationState} field onto {@link ConversationHistory} correctly, that {@link
 * ConversationHistoryService#statistics()} returns {@link ConversationStatistics#empty()} when no
 * conversation has produced a message yet, and that it correctly aggregates an average turn count
 * and a phase distribution over {@link ConversationHistoryRepository#findLatestTurnPerConversation()}
 * -- mirroring {@code TutorHistoryServiceTest}'s coverage style from Chapter 10A, adapted for a
 * per-turn (rather than per-session) history table.
 */
@ExtendWith(MockitoExtension.class)
class ConversationHistoryServiceTest {

    @Mock
    private ConversationHistoryRepository repository;

    private ConversationHistoryService service;

    @BeforeEach
    void setUp() {
        service = new ConversationHistoryService(repository);
    }

    private ConversationResponse response() {
        return ConversationResponse.of("conv-tutor-1", "Hi!", ConversationMessageType.GREETING,
                ConversationState.ConversationPhase.ACTIVE, 1, "Say hello.", 10L, 20L);
    }

    private ConversationState state() {
        return ConversationState.initial().withTurn(ConversationMessageType.GREETING, 1);
    }

    @Test
    void recordMapsResponseAndStateFieldsOntoHistoryEntity() {
        when(repository.save(any(ConversationHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConversationHistory history = service.record("tutor-1", response(), state());

        assertThat(history.getConversationId()).isEqualTo("conv-tutor-1");
        assertThat(history.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(history.getStudentId()).isEqualTo(10L);
        assertThat(history.getSessionId()).isEqualTo(20L);
        assertThat(history.getTurnNumber()).isEqualTo(1);
        assertThat(history.getMessageType()).isEqualTo("GREETING");
        assertThat(history.getMessage()).isEqualTo("Hi!");
        assertThat(history.getConversationState()).isEqualTo("ACTIVE");
        assertThat(history.getCurrentTutorStep()).isEqualTo(1);
        assertThat(history.getExpectedStudentAction()).isEqualTo("Say hello.");

        ArgumentCaptor<ConversationHistory> captor = ArgumentCaptor.forClass(ConversationHistory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new ConversationHistory()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forConversationDelegatesToRepository() {
        when(repository.findByConversationIdOrderByTurnNumberAsc("conv-tutor-1"))
                .thenReturn(List.of(new ConversationHistory()));

        assertThat(service.forConversation("conv-tutor-1")).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new ConversationHistory()));

        assertThat(service.recent()).hasSize(1);
    }

    @Test
    void statisticsReturnsEmptyWhenNoConversationsRecorded() {
        when(repository.findLatestTurnPerConversation()).thenReturn(List.of());

        assertThat(service.statistics()).isEqualTo(ConversationStatistics.empty());
    }

    @Test
    void statisticsAggregatesAverageTurnCountAndPhaseDistribution() {
        ConversationHistory active = new ConversationHistory();
        active.setTurnNumber(3);
        active.setConversationState("ACTIVE");

        ConversationHistory completed = new ConversationHistory();
        completed.setTurnNumber(7);
        completed.setConversationState("COMPLETED");

        when(repository.findLatestTurnPerConversation()).thenReturn(List.of(active, completed));

        ConversationStatistics statistics = service.statistics();

        assertThat(statistics.totalConversations()).isEqualTo(2);
        assertThat(statistics.averageTurnCount()).isEqualTo(5.0);
        assertThat(statistics.phaseDistribution())
                .containsEntry("ACTIVE", 1L)
                .containsEntry("COMPLETED", 1L);
    }
}
