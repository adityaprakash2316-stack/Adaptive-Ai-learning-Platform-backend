package com.smart.tutor.knowledgegap;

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
class KnowledgeGapHistoryServiceTest {

    @Mock
    private KnowledgeGapHistoryRepository repository;

    private KnowledgeGapHistoryService service;

    @BeforeEach
    void setUp() {
        service = new KnowledgeGapHistoryService(repository);
    }

    private KnowledgeGapReport report() {
        KnowledgeGapScore severity = KnowledgeGapScore.of(0.6);
        KnowledgeGapConfidence confidence = KnowledgeGapConfidence.of(0.6);
        KnowledgeGapSummary summary = KnowledgeGapSummary.of("Headline", List.of("Highlight"));
        return KnowledgeGapReport.of("gap-1-100", 1L, List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), severity, confidence, List.of("Recursion"), summary);
    }

    @Test
    void recordMapsReportFieldsOntoKnowledgeGapHistoryAndSaves() {
        when(repository.save(any(KnowledgeGapHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        KnowledgeGapHistory saved = service.record(report());

        ArgumentCaptor<KnowledgeGapHistory> captor = ArgumentCaptor.forClass(KnowledgeGapHistory.class);
        verify(repository).save(captor.capture());
        KnowledgeGapHistory history = captor.getValue();

        assertThat(history.getGapId()).isEqualTo("gap-1-100");
        assertThat(history.getStudentId()).isEqualTo(1L);
        assertThat(history.getSeverityValue()).isEqualTo(0.6);
        assertThat(history.getSeverityBand()).isEqualTo("MEDIUM");
        assertThat(history.getConfidenceValue()).isEqualTo(0.6);
        assertThat(history.getConfidenceBand()).isEqualTo("MEDIUM");
        assertThat(history.getHeadline()).isEqualTo("Headline");
        assertThat(history.getHighlights()).containsExactly("Highlight");
        assertThat(history.getRevisionAreas()).containsExactly("Recursion");
        assertThat(saved).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new KnowledgeGapHistory()));

        List<KnowledgeGapHistory> historyList = service.forStudent(1L);

        assertThat(historyList).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new KnowledgeGapHistory()));

        List<KnowledgeGapHistory> historyList = service.recent();

        assertThat(historyList).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
