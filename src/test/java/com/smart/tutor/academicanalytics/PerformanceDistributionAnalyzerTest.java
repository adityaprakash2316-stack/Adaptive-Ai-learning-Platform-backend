package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.insights.InsightsTestFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerformanceDistributionAnalyzerTest {

    @Mock private LearningAnalyticsService learningAnalyticsService;

    @Test
    void bucketsStudentsByMasteryBand() {
        when(learningAnalyticsService.preview(1L)).thenReturn(reportWithMastery(0.1));
        when(learningAnalyticsService.preview(2L)).thenReturn(reportWithMastery(0.9));

        PerformanceDistributionAnalyzer analyzer = new PerformanceDistributionAnalyzer(learningAnalyticsService);
        PerformanceDistribution result = analyzer.analyze(List.of(1L, 2L));

        assertThat(result.masteryBuckets()).hasSize(5);
        assertThat(result.masteryBuckets().get(0).count()).isEqualTo(1);
        assertThat(result.masteryBuckets().get(4).count()).isEqualTo(1);
    }

    private static LearningAnalyticsReport reportWithMastery(double masteryValue) {
        LearningAnalyticsReport base = InsightsTestFixtures.analyticsReport();
        return new LearningAnalyticsReport(base.analyticsId(), base.studentId(), base.learningSummary(),
                com.smart.tutor.analytics.LearningStatistics.of("mastery",
                        com.smart.tutor.analytics.LearningAnalyticsScore.of(masteryValue),
                        com.smart.tutor.analytics.LearningAnalyticsTrend.of("mastery", List.of(masteryValue)), 5),
                base.engagementStatistics(), base.accuracyStatistics(), base.learningVelocity(),
                base.trendAnalysis(), base.insights(), base.chartsData(), base.timestamp());
    }
}
