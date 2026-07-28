package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class AcademicKpiEngine {

    private static final double AT_RISK_MASTERY_THRESHOLD = 0.4;

    private final LearningAnalyticsService learningAnalyticsService;

    public AcademicKpiEngine(LearningAnalyticsService learningAnalyticsService) {
        this.learningAnalyticsService = learningAnalyticsService;
    }

    public AcademicKpiSet compute(List<Long> studentIds) {
        Objects.requireNonNull(studentIds, "studentIds");
        if (studentIds.isEmpty()) {
            return AcademicKpiSet.empty();
        }

        List<LearningAnalyticsReport> reports = studentIds.stream()
                .distinct()
                .map(learningAnalyticsService::preview)
                .toList();

        double avgMastery = reports.stream().mapToDouble(r -> r.masteryStatistics().value()).average().orElse(0.0);
        double avgEngagement = reports.stream().mapToDouble(r -> r.engagementStatistics().value()).average().orElse(0.0);
        double avgAccuracy = reports.stream().mapToDouble(r -> r.accuracyStatistics().value()).average().orElse(0.0);
        double avgVelocity = reports.stream().mapToDouble(r -> r.learningVelocity().value()).average().orElse(0.0);

        List<Long> atRiskIds = reports.stream()
                .filter(r -> r.masteryStatistics().value() < AT_RISK_MASTERY_THRESHOLD)
                .map(LearningAnalyticsReport::studentId)
                .toList();

        long activeCount = reports.stream().filter(r -> r.masteryStatistics().sampleSize() > 0).count();

        double atRiskRate = reports.isEmpty() ? 0.0 : (double) atRiskIds.size() / reports.size();

        return new AcademicKpiSet(reports.size(), avgMastery, avgEngagement, avgAccuracy, avgVelocity,
                atRiskIds.size(), atRiskRate, activeCount, atRiskIds);
    }
}
