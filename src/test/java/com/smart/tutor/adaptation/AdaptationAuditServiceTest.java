package com.smart.tutor.adaptation;

import com.smart.tutor.model.AdaptationAudit;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.repository.AdaptationAuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdaptationAuditServiceTest {

    @Mock
    private AdaptationAuditRepository repository;

    private AdaptationAuditService service;

    @BeforeEach
    void setUp() {
        service = new AdaptationAuditService(repository);
    }

    private AdaptationHistory row(String state, double performance, List<String> strengths,
                                   List<String> improvementAreas) {
        AdaptationHistory history = new AdaptationHistory();
        history.setAdaptationState(state);
        history.setOverallSessionPerformance(performance);
        history.setStrengths(strengths);
        history.setImprovementAreas(improvementAreas);
        return history;
    }

    @Test
    void recordDerivesCountsAndAveragesFromGivenHistoryRows() {
        when(repository.save(any(AdaptationAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));
        List<AdaptationHistory> sessionHistory = List.of(
                row("DEVELOPING", 0.4, List.of(), List.of("Base cases")),
                row("PROFICIENT", 0.8, List.of("Strong recall"), List.of()));

        AdaptationAudit audit = service.record("tutor-1", 10L, 20L, sessionHistory);

        assertThat(audit.getTutorSessionId()).isEqualTo("tutor-1");
        assertThat(audit.getStudentId()).isEqualTo(10L);
        assertThat(audit.getSessionId()).isEqualTo(20L);
        assertThat(audit.getAdaptationCount()).isEqualTo(2);
        assertThat(audit.getAverageSessionPerformance()).isCloseTo(0.6, within(0.0001));
        assertThat(audit.getReinforcedConceptCount()).isEqualTo(1);
        assertThat(audit.getFlaggedConceptCount()).isEqualTo(1);
        assertThat(audit.getFinalAdaptationState()).isEqualTo("PROFICIENT");

        ArgumentCaptor<AdaptationAudit> captor = ArgumentCaptor.forClass(AdaptationAudit.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue()).isSameAs(audit);
    }

    @Test
    void recordDefaultsFinalStateToDevelopingWhenHistoryIsEmpty() {
        when(repository.save(any(AdaptationAudit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AdaptationAudit audit = service.record("tutor-1", 10L, 20L, List.of());

        assertThat(audit.getAdaptationCount()).isZero();
        assertThat(audit.getFinalAdaptationState()).isEqualTo("DEVELOPING");
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(10L)).thenReturn(List.of(new AdaptationAudit()));

        assertThat(service.forStudent(10L)).hasSize(1);
    }

    @Test
    void forSessionDelegatesToRepository() {
        when(repository.findByTutorSessionIdOrderByCreatedAtDesc("tutor-1"))
                .thenReturn(List.of(new AdaptationAudit()));

        assertThat(service.forSession("tutor-1")).hasSize(1);
    }

    @Test
    void recentDelegatesToRepository() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new AdaptationAudit()));

        assertThat(service.recent()).hasSize(1);
    }
}
