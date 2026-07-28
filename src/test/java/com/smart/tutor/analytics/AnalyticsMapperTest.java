package com.smart.tutor.analytics;

import com.smart.tutor.analytics.dto.AnalyticsDTO;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsMapperTest {

    private final AnalyticsMapper mapper = new AnalyticsMapper();

    @Test
    void toDtoMapsAllReportFieldsOntoDto() {
        LearningStatistics mastery = LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.8),
                LearningAnalyticsTrend.of("mastery", List.of()), 5);
        LearningStatistics engagement = LearningStatistics.of("engagement", LearningAnalyticsScore.of(0.6),
                LearningAnalyticsTrend.of("engagement", List.of()), 5);
        LearningStatistics accuracy = LearningStatistics.of("accuracy", LearningAnalyticsScore.of(0.7),
                LearningAnalyticsTrend.of("accuracy", List.of()), 5);
        LearningAnalyticsInsight insight = LearningAnalyticsInsight.of(
                LearningAnalyticsInsight.Type.STRONGEST_TOPIC, "desc", "Loops");
        Map<String, List<Double>> chartsData = Map.of("mastery", List.of(0.1, 0.2));

        LearningAnalyticsReport report = LearningAnalyticsReport.of("analytics-1", 1L,
                LearningAnalyticsSummary.of("Headline", List.of("Highlight")), mastery, engagement, accuracy,
                LearningAnalyticsScore.of(0.9), List.of(), List.of(insight), chartsData);

        AnalyticsDTO dto = mapper.toDto(report);

        assertThat(dto.analyticsId()).isEqualTo("analytics-1");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.headline()).isEqualTo("Headline");
        assertThat(dto.highlights()).containsExactly("Highlight");
        assertThat(dto.masteryScore()).isEqualTo(0.8);
        assertThat(dto.masteryBand()).isEqualTo(LearningAnalyticsScore.Band.HIGH);
        assertThat(dto.engagementScore()).isEqualTo(0.6);
        assertThat(dto.accuracyScore()).isEqualTo(0.7);
        assertThat(dto.learningVelocityValue()).isEqualTo(0.9);
        assertThat(dto.learningVelocityBand()).isEqualTo(LearningAnalyticsScore.Band.HIGH);
        assertThat(dto.insights()).containsExactly(insight);
        assertThat(dto.chartsData()).isEqualTo(chartsData);
        assertThat(dto.timestamp()).isEqualTo(report.timestamp());
    }
}
