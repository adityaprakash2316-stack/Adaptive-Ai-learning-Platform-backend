package com.smart.tutor.analytics.dto;

import com.smart.tutor.analytics.LearningAnalyticsInsight;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsTrend;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record AnalyticsDTO(
        String analyticsId,
        Long studentId,
        String headline,
        List<String> highlights,
        double masteryScore,
        LearningAnalyticsScore.Band masteryBand,
        double engagementScore,
        LearningAnalyticsScore.Band engagementBand,
        double accuracyScore,
        LearningAnalyticsScore.Band accuracyBand,
        double learningVelocityValue,
        LearningAnalyticsScore.Band learningVelocityBand,
        List<LearningAnalyticsTrend> trendAnalysis,
        List<LearningAnalyticsInsight> insights,
        Map<String, List<Double>> chartsData,
        LocalDateTime timestamp) {

    public AnalyticsDTO {
        Objects.requireNonNull(analyticsId, "analyticsId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(headline, "headline");
        Objects.requireNonNull(masteryBand, "masteryBand");
        Objects.requireNonNull(engagementBand, "engagementBand");
        Objects.requireNonNull(accuracyBand, "accuracyBand");
        Objects.requireNonNull(learningVelocityBand, "learningVelocityBand");
        Objects.requireNonNull(timestamp, "timestamp");
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
        trendAnalysis = trendAnalysis == null ? List.of() : List.copyOf(trendAnalysis);
        insights = insights == null ? List.of() : List.copyOf(insights);
        chartsData = chartsData == null ? Map.of() : Map.copyOf(chartsData);
    }
}
