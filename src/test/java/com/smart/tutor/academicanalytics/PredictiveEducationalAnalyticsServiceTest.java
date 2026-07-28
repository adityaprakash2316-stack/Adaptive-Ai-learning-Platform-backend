package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.AnalyticsHistoryService;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.model.AnalyticsHistory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PredictiveEducationalAnalyticsServiceTest {

    @Mock private LearningAnalyticsService learningAnalyticsService;
    @Mock private AnalyticsHistoryService analyticsHistoryService;

    @Test
    void projectsForwardFromRisingWeeklyAverages() {
        AnalyticsHistory week1 = snapshot(0.4, LocalDateTime.now().minusWeeks(3));
        AnalyticsHistory week2 = snapshot(0.5, LocalDateTime.now().minusWeeks(2));
        AnalyticsHistory week3 = snapshot(0.6, LocalDateTime.now().minusWeeks(1));
        when(analyticsHistoryService.forStudent(1L)).thenReturn(List.of(week1, week2, week3));
        when(learningAnalyticsService.preview(1L)).thenReturn(InsightsTestFixtures.analyticsReport());

        PredictiveEducationalAnalyticsService service = new PredictiveEducationalAnalyticsService(
                learningAnalyticsService, new HistoricalAnalyticsService(analyticsHistoryService));

        PredictiveInsight result = service.analyze(List.of(1L));

        assertThat(result.projectionSlopePerWeek()).isGreaterThan(0.0);
        assertThat(result.methodology()).isNotBlank();
    }

    private static AnalyticsHistory snapshot(double mastery, LocalDateTime timestamp) {
        AnalyticsHistory h = new AnalyticsHistory();
        h.setMasteryScore(mastery);
        h.setEngagementScore(mastery);
        h.setAccuracyScore(mastery);
        h.setGeneratedAt(timestamp);
        return h;
    }
}
