package com.smart.tutor.reflection;

import com.smart.tutor.model.ReflectionHistory;
import com.smart.tutor.repository.ReflectionHistoryRepository;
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

@ExtendWith(MockitoExtension.class)
class ReflectionHistoryServiceTest {

    @Mock
    private ReflectionHistoryRepository repository;

    private ReflectionHistoryService service;

    @BeforeEach
    void setUp() {
        service = new ReflectionHistoryService(repository);
    }

    private ReflectionReport report() {
        ReflectionScore score = ReflectionScore.of(0.7);
        ReflectionConfidence confidence = ReflectionConfidence.of(0.6);
        ReflectionSummary summary = ReflectionSummary.of("Headline", List.of("Highlight"));
        return ReflectionReport.of("reflection-1-100", 1L, score, score, score, score, score, score, score,
                List.of(), List.of(), List.of(), confidence, List.of(), summary);
    }

    @Test
    void recordMapsReportFieldsOntoReflectionHistoryAndSaves() {
        when(repository.save(any(ReflectionHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReflectionHistory saved = service.record(report());

        ArgumentCaptor<ReflectionHistory> captor = ArgumentCaptor.forClass(ReflectionHistory.class);
        verify(repository).save(captor.capture());
        ReflectionHistory history = captor.getValue();

        assertThat(history.getReflectionId()).isEqualTo("reflection-1-100");
        assertThat(history.getStudentId()).isEqualTo(1L);
        assertThat(history.getReflectionScoreValue()).isEqualTo(0.7);
        assertThat(history.getConfidenceValue()).isEqualTo(0.6);
        assertThat(history.getHeadline()).isEqualTo("Headline");
        assertThat(saved).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new ReflectionHistory()));

        List<ReflectionHistory> result = service.forStudent(1L);

        assertThat(result).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new ReflectionHistory()));

        List<ReflectionHistory> result = service.recent();

        assertThat(result).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
