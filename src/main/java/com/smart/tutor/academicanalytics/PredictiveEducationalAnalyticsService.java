package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PredictiveEducationalAnalyticsService {

    private final LearningAnalyticsService learningAnalyticsService;
    private final HistoricalAnalyticsService historicalAnalyticsService;

    public PredictiveEducationalAnalyticsService(LearningAnalyticsService learningAnalyticsService,
                                                  HistoricalAnalyticsService historicalAnalyticsService) {
        this.learningAnalyticsService = learningAnalyticsService;
        this.historicalAnalyticsService = historicalAnalyticsService;
    }

    public PredictiveInsight analyze(List<Long> studentIds) {
        Objects.requireNonNull(studentIds, "studentIds");
        List<HistoricalTrendPoint> weeklyPoints = historicalAnalyticsService.analyze(studentIds);

        double currentAverage = weeklyPoints.isEmpty() ? 0.0 : weeklyPoints.get(weeklyPoints.size() - 1).averageMastery();
        double slopePerWeek = linearSlope(weeklyPoints);
        double projected = clamp(currentAverage + slopePerWeek * (30.0 / 7.0));

        List<Long> predictedAtRisk = studentIds.stream()
                .distinct()
                .filter(id -> isDeclining(id))
                .toList();

        String methodology = "Ordinary-least-squares slope over the last "
                + weeklyPoints.size() + " weekly average-mastery points (from AnalyticsHistory), "
                + "projected 30 days forward. At-risk students are those whose individual mastery trend "
                + "(LearningAnalyticsReport#trendAnalysis) is currently DECLINING. No external ML service is called.";

        return new PredictiveInsight(currentAverage, projected, slopePerWeek, predictedAtRisk, methodology);
    }

    private boolean isDeclining(Long studentId) {
        return learningAnalyticsService.preview(studentId).trendAnalysis().stream()
                .filter(t -> t.metricName().equals("mastery"))
                .anyMatch(t -> t.direction() == LearningAnalyticsTrend.Direction.DECLINING);
    }

    private static double linearSlope(List<HistoricalTrendPoint> points) {
        int n = points.size();
        if (n < 2) {
            return 0.0;
        }
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (int i = 0; i < n; i++) {
            double x = i;
            double y = points.get(i).averageMastery();
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }
        double denominator = (n * sumXX) - (sumX * sumX);
        if (denominator == 0.0) {
            return 0.0;
        }
        return ((n * sumXY) - (sumX * sumY)) / denominator;
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
