package com.smart.tutor.analytics;

import com.smart.tutor.analytics.dto.AnalyticsDTO;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsMapper {

    public AnalyticsDTO toDto(LearningAnalyticsReport report) {
        return new AnalyticsDTO(
                report.analyticsId(),
                report.studentId(),
                report.learningSummary().headline(),
                report.learningSummary().highlights(),
                report.masteryStatistics().value(),
                report.masteryStatistics().band(),
                report.engagementStatistics().value(),
                report.engagementStatistics().band(),
                report.accuracyStatistics().value(),
                report.accuracyStatistics().band(),
                report.learningVelocity().value(),
                report.learningVelocity().band(),
                report.trendAnalysis(),
                report.insights(),
                report.chartsData(),
                report.timestamp());
    }
}
