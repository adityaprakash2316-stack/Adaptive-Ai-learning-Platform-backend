package com.smart.tutor.adaptive;

import com.smart.tutor.model.TutorAudit;
import com.smart.tutor.repository.TutorAuditRepository;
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
 * Unit tests for {@link TutorAuditService}.
 *
 * <p>Verifies {@link TutorAuditService#record(TutorSession, int)} maps a session's final {@link
 * TutorState} onto a {@link TutorAudit} row correctly, including the explicitly passed {@code
 * actionCount}, and that the three read methods delegate to the matching repository finder --
 * mirroring {@code ExecutionAuditServiceTest} in Chapter 9F.
 */
@ExtendWith(MockitoExtension.class)
class TutorAuditServiceTest {

    @Mock
    private TutorAuditRepository repository;

    private TutorAuditService service;

    @BeforeEach
    void setUp() {
        service = new TutorAuditService(repository);
    }

    private TutorSession completedSession() {
        TutorContext.StepSnapshot step = new TutorContext.StepSnapshot(
                1, "SESSION_COMPLETION", "CLOSING", "description", "objective", "outcome", 5);
        TutorContext context = new TutorContext(
                "exec-1", "plan-1", 10L, 20L, List.of(step), Set.of(), Set.of(), 10, LocalDateTime.now());
        TutorState state = new TutorState(TutorStatus.COMPLETED, 0, 1, 100.0, "objective", LocalDateTime.now());
        return new TutorSession("tutor-1", 10L, 20L, context, state, List.of(), LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void recordMapsSessionFieldsAndActionCountOntoAuditEntity() {
        when(repository.save(any(TutorAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TutorAudit audit = service.record(completedSession(), 4);

        assertThat(audit.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(audit.getStudentId()).isEqualTo(10L);
        assertThat(audit.getSessionId()).isEqualTo(20L);
        assertThat(audit.getActionCount()).isEqualTo(4);
        assertThat(audit.getFinalStatus()).isEqualTo("COMPLETED");
        assertThat(audit.getCompletionPercentage()).isEqualTo(100.0);

        ArgumentCaptor<TutorAudit> captor = ArgumentCaptor.forClass(TutorAudit.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(audit);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new TutorAudit()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findBySessionIdOrderByCreatedAtDesc(20L)).thenReturn(List.of(new TutorAudit()));

        assertThat(service.forSession(20L)).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new TutorAudit()));

        assertThat(service.recent()).hasSize(1);
    }
}
