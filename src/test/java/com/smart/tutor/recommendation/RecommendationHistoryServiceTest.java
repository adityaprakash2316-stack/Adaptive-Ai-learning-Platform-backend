package com.smart.tutor.recommendation;

import com.smart.tutor.model.RecommendationHistory;
import com.smart.tutor.repository.RecommendationHistoryRepository;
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
class RecommendationHistoryServiceTest {

    @Mock
    private RecommendationHistoryRepository repository;

    private RecommendationHistoryService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationHistoryService(repository);
    }

    private RecommendationResult result() {
        RecommendationScore score = RecommendationScore.of(0.7);
        RecommendationConfidence confidence = RecommendationConfidence.of(0.7);
        RecommendationSummary summary = RecommendationSummary.of("Headline", List.of("Highlight"));
        return RecommendationResult.of("recommendation-1-100", 1L, List.of(), List.of(), List.of(), List.of(),
                RecommendationResult.Priority.MEDIUM, score, confidence, List.of(), summary);
    }

    @Test
    void recordMapsResultFieldsOntoRecommendationHistoryAndSaves() {
        when(repository.save(any(RecommendationHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RecommendationHistory saved = service.record(result());

        ArgumentCaptor<RecommendationHistory> captor = ArgumentCaptor.forClass(RecommendationHistory.class);
        verify(repository).save(captor.capture());
        RecommendationHistory history = captor.getValue();

        assertThat(history.getRecommendationId()).isEqualTo("recommendation-1-100");
        assertThat(history.getStudentId()).isEqualTo(1L);
        assertThat(history.getPriority()).isEqualTo("MEDIUM");
        assertThat(history.getScoreValue()).isEqualTo(0.7);
        assertThat(history.getScoreBand()).isEqualTo("MEDIUM");
        assertThat(history.getConfidenceValue()).isEqualTo(0.7);
        assertThat(history.getConfidenceBand()).isEqualTo("MEDIUM");
        assertThat(history.getHeadline()).isEqualTo("Headline");
        assertThat(history.getHighlights()).containsExactly("Highlight");
        assertThat(saved).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new RecommendationHistory()));

        List<RecommendationHistory> historyList = service.forStudent(1L);

        assertThat(historyList).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new RecommendationHistory()));

        List<RecommendationHistory> historyList = service.recent();

        assertThat(historyList).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
