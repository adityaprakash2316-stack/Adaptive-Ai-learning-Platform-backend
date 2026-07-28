package com.smart.tutor.academicanalytics;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record AcademicAnalyticsReport(String reportId, ScopeType scopeType, Long scopeId, String scopeName,
                                       AcademicKpiSet kpis, PerformanceDistribution performanceDistribution,
                                       AttendanceInsight attendance, LearningOutcomeInsight learningOutcomes,
                                       List<HistoricalTrendPoint> historicalTrend, PredictiveInsight predictive,
                                       LocalDateTime generatedAt) {

    public AcademicAnalyticsReport {
        Objects.requireNonNull(reportId, "reportId");
        Objects.requireNonNull(scopeType, "scopeType");
        Objects.requireNonNull(kpis, "kpis");
        Objects.requireNonNull(performanceDistribution, "performanceDistribution");
        Objects.requireNonNull(learningOutcomes, "learningOutcomes");
        historicalTrend = historicalTrend == null ? List.of() : List.copyOf(historicalTrend);
        Objects.requireNonNull(predictive, "predictive");
        Objects.requireNonNull(generatedAt, "generatedAt");
    }

    public enum ScopeType { STUDENT, CLASSROOM, COURSE, INSTITUTION, TEACHER }
}
