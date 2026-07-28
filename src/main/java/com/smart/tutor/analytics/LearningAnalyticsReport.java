package com.smart.tutor.analytics;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record LearningAnalyticsReport(
        String analyticsId,
        Long studentId,
        LearningAnalyticsSummary learningSummary,
        LearningStatistics masteryStatistics,
        LearningStatistics engagementStatistics,
        LearningStatistics accuracyStatistics,
        LearningAnalyticsScore learningVelocity,
        List<LearningAnalyticsTrend> trendAnalysis,
        List<LearningAnalyticsInsight> insights,
        Map<String, List<Double>> chartsData,
        LocalDateTime timestamp) {

    public LearningAnalyticsReport {
        Objects.requireNonNull(analyticsId, "analyticsId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(learningSummary, "learningSummary");
        Objects.requireNonNull(masteryStatistics, "masteryStatistics");
        Objects.requireNonNull(engagementStatistics, "engagementStatistics");
        Objects.requireNonNull(accuracyStatistics, "accuracyStatistics");
        Objects.requireNonNull(learningVelocity, "learningVelocity");
        Objects.requireNonNull(timestamp, "timestamp");
        trendAnalysis = trendAnalysis == null ? List.of() : List.copyOf(trendAnalysis);
        insights = insights == null ? List.of() : List.copyOf(insights);
        chartsData = chartsData == null ? Map.of() : Map.copyOf(chartsData);
    }

    public static LearningAnalyticsReport of(String analyticsId, Long studentId,
                                              LearningAnalyticsSummary learningSummary,
                                              LearningStatistics masteryStatistics,
                                              LearningStatistics engagementStatistics,
                                              LearningStatistics accuracyStatistics,
                                              LearningAnalyticsScore learningVelocity,
                                              List<LearningAnalyticsTrend> trendAnalysis,
                                              List<LearningAnalyticsInsight> insights,
                                              Map<String, List<Double>> chartsData) {
        return new LearningAnalyticsReport(analyticsId, studentId, learningSummary, masteryStatistics,
                engagementStatistics, accuracyStatistics, learningVelocity, trendAnalysis, insights, chartsData,
                LocalDateTime.now());
    }
}
