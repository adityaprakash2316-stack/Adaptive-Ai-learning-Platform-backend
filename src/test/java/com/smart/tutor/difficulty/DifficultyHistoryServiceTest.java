package com.smart.tutor.difficulty;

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
class DifficultyHistoryServiceTest {

    @Mock
    private DifficultyHistoryRepository repository;

    private DifficultyHistoryService service;

    @BeforeEach
    void setUp() {
        service = new DifficultyHistoryService(repository);
    }

    private DifficultyProfile profile() {
        DifficultySummary summary = DifficultySummary.of("headline", List.of("highlight-1"));
        return DifficultyProfile.of("difficulty-1-100", 1L, DifficultyLevel.CHALLENGING, DifficultyScore.of(0.8),
                DifficultyConfidence.of(0.7), "explanation", List.of("factor-1"), summary);
    }

    @Test
    void recordMapsProfileFieldsOntoDifficultyHistoryAndSaves() {
        when(repository.save(any(DifficultyHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DifficultyHistory saved = service.record(profile());

        ArgumentCaptor<DifficultyHistory> captor = ArgumentCaptor.forClass(DifficultyHistory.class);
        verify(repository).save(captor.capture());
        DifficultyHistory history = captor.getValue();

        assertThat(history.getDifficultyId()).isEqualTo("difficulty-1-100");
        assertThat(history.getStudentId()).isEqualTo(1L);
        assertThat(history.getRecommendedDifficulty()).isEqualTo("CHALLENGING");
        assertThat(history.getChallengeScoreValue()).isEqualTo(0.8);
        assertThat(history.getChallengeScoreBand()).isEqualTo("HIGH");
        assertThat(history.getConfidenceValue()).isEqualTo(0.7);
        assertThat(history.getConfidenceBand()).isEqualTo("MEDIUM");
        assertThat(history.getExplanation()).isEqualTo("explanation");
        assertThat(history.getSupportingFactors()).containsExactly("factor-1");
        assertThat(history.getHighlights()).containsExactly("highlight-1");
        assertThat(saved).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new DifficultyHistory()));

        List<DifficultyHistory> historyList = service.forStudent(1L);

        assertThat(historyList).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new DifficultyHistory()));

        List<DifficultyHistory> historyList = service.recent();

        assertThat(historyList).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
