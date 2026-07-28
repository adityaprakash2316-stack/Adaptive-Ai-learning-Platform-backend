package com.smart.tutor.analytics;

import com.smart.tutor.model.AnalyticsHistory;
import com.smart.tutor.repository.AnalyticsHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsHistoryServiceTest {

    @Mock
    private AnalyticsHistoryRepository repository;

    private AnalyticsHistoryService service;

    @BeforeEach
    void setUp() {
        service = new AnalyticsHistoryService(repository);
    }

    private LearningAnalyticsReport report() {
        LearningStatistics mastery = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.8),
                LearningAnalyticsTrend.of("mastery", List.of()), 5);
        LearningStatistics engagement = LearningStatistics.of("engagement", LearningAnalyticsScore.of(0.6),
                LearningAnalyticsTrend.of("engagement", List.of()), 5);
        LearningStatistics accuracy = LearningStatistics.of("accuracy", LearningAnalyticsScore.of(0.7),
                LearningAnalyticsTrend.of("accuracy", List.of()), 5);
        LearningAnalyticsInsight insight = LearningAnalyticsInsight.of(
                LearningAnalyticsInsight.Type.STRONGEST_TOPIC, "desc", "Loops");

        return LearningAnalyticsReport.of("analytics-1", 1L,
                LearningAnalyticsSummary.of("Headline", List.of("Highlight")), mastery, engagement, accuracy,
                LearningAnalyticsScore.of(0.9), List.of(), List.of(insight), Map.of());
    }

    @Test
    void recordMapsReportFieldsOntoAnalyticsHistoryAndSaves() {
        when(repository.save(any(AnalyticsHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AnalyticsHistory saved = service.record(report());

        ArgumentCaptor<AnalyticsHistory> captor = ArgumentCaptor.forClass(AnalyticsHistory.class);
        verify(repository).save(captor.capture());
        AnalyticsHistory history = captor.getValue();

        assertThat(history.getAnalyticsId()).isEqualTo("analytics-1");
        assertThat(history.getStudentId()).isEqualTo(1L);
        assertThat(history.getHeadline()).isEqualTo("Headline");
        assertThat(history.getMasteryScore()).isEqualTo(0.8);
        assertThat(history.getMasteryBand()).isEqualTo("HIGH");
        assertThat(history.getEngagementScore()).isEqualTo(0.6);
        assertThat(history.getAccuracyScore()).isEqualTo(0.7);
        assertThat(history.getLearningVelocityValue()).isEqualTo(0.9);
        assertThat(history.getInsightCount()).isEqualTo(1);
        assertThat(saved).isSameAs(history);
    }

    @Test
    void forStudentDelegatesToRepository() {
        when(repository.findByStudentIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(new AnalyticsHistory()));

        List<AnalyticsHistory> result = service.forStudent(1L);

        assertThat(result).hasSize(1);
        verify(repository).findByStudentIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recentDelegatesToRepositoryTop50Query() {
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(new AnalyticsHistory()));

        List<AnalyticsHistory> result = service.recent();

        assertThat(result).hasSize(1);
        verify(repository).findTop50ByOrderByCreatedAtDesc();
    }
}
