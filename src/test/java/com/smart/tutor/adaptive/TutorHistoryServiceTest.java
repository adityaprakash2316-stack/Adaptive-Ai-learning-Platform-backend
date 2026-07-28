package com.smart.tutor.adaptive;

import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.repository.TutorHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TutorHistoryService}.
 *
 * <p>Verifies {@link TutorHistoryService#record(TutorSession)} maps every relevant {@link
 * TutorSession}/{@link TutorState} field onto {@link TutorHistory} correctly, that {@link
 * TutorHistoryService#statistics()} treats a {@code null} repository average as {@code 0.0}
 * rather than propagating a {@code NullPointerException}, and that an empty repository yields
 * {@link TutorStatistics#empty()} -- mirroring {@code ExecutionHistoryServiceTest} in Chapter
 * 9F.
 */
@ExtendWith(MockitoExtension.class)
class TutorHistoryServiceTest {

    @Mock
    private TutorHistoryRepository repository;

    private TutorHistoryService service;

    @BeforeEach
    void setUp() {
        service = new TutorHistoryService(repository);
    }

    private TutorSession completedSession() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "SESSION_COMPLETION", "CLOSING", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = new TutorState(TutorStatus.COMPLETED, 0, 1, 100.0, "objective", LocalDateTime.now());
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(),
                LocalDateTime.of(2026, 7, 1, 9, 0), LocalDateTime.of(2026, 7, 1, 9, 15));
    }

    @Test
    void recordMapsSessionFieldsOntoHistoryEntity() {
        when(repository.save(any(TutorHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TutorHistory history = service.record(completedSession());

        assertThat(history.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(history.getExecutionPlanId()).isEqualTo("exec-1");
        assertThat(history.getStudentId()).isEqualTo(10L);
        assertThat(history.getSessionId()).isEqualTo(20L);
        assertThat(history.getFinalStatus()).isEqualTo("COMPLETED");
        assertThat(history.getTotalSteps()).isEqualTo(1);
        assertThat(history.getCurrentStepAtEnd()).isEqualTo(1);
        assertThat(history.getCompletionPercentage()).isEqualTo(100.0);
        assertThat(history.getStartedAt()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 0));
        assertThat(history.getEndedAt()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 15));

        ArgumentCaptor<TutorHistory> captor = ArgumentCaptor.forClass(TutorHistory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new TutorHistory()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new TutorHistory()));

        assertThat(service.recent()).hasSize(1);
    }

    @Test
    void statisticsReturnsEmptyWhenNoHistoryStored() {
        when(repository.count()).thenReturn(0L);

        assertThat(service.statistics()).isEqualTo(TutorStatistics.empty());
    }

    @Test
    void statisticsTreatsNullAverageAsZero() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageCompletionPercentage()).thenReturn(null);
        when(repository.countByFinalStatus("COMPLETED")).thenReturn(3L);
        when(repository.countByFinalStatus("CANCELLED")).thenReturn(2L);

        TutorStatistics statistics = service.statistics();

        assertThat(statistics.averageCompletionPercentage()).isEqualTo(0.0);
    }

    @Test
    void statisticsBuildsStatusDistribution() {
        when(repository.count()).thenReturn(5L);
        when(repository.averageCompletionPercentage()).thenReturn(82.5);
        when(repository.countByFinalStatus("COMPLETED")).thenReturn(4L);
        when(repository.countByFinalStatus("CANCELLED")).thenReturn(1L);

        TutorStatistics statistics = service.statistics();

        assertThat(statistics.totalSessions()).isEqualTo(5L);
        assertThat(statistics.averageCompletionPercentage()).isEqualTo(82.5);
        assertThat(statistics.statusDistribution())
                .containsEntry("COMPLETED", 4L)
                .containsEntry("CANCELLED", 1L);
    }
}
