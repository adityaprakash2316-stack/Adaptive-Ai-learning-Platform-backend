package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsTrend;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Learning Trend Analysis (Learning Insights Engine). See {@link LearningTrendInsight}.
 */
@Component
public class LearningTrendAnalyzer {

    public LearningTrendInsight analyze(InsightsContext context) {
        Objects.requireNonNull(context, "context");
        List<LearningAnalyticsTrend> trends = context.analyticsReport().trendAnalysis();

        long improving = trends.stream().filter(t -> t.direction() == LearningAnalyticsTrend.Direction.IMPROVING).count();
        long declining = trends.stream().filter(t -> t.direction() == LearningAnalyticsTrend.Direction.DECLINING).count();

        String narrative;
        if (trends.isEmpty()) {
            narrative = "Not enough historical data yet to compute a trend.";
        } else if (declining == 0 && improving > 0) {
            narrative = "Improving across all " + improving + " tracked metric(s): "
                    + namesOf(trends, LearningAnalyticsTrend.Direction.IMPROVING) + ".";
        } else if (improving == 0 && declining > 0) {
            narrative = "Declining across " + declining + " tracked metric(s): "
                    + namesOf(trends, LearningAnalyticsTrend.Direction.DECLINING) + " -- worth a closer look.";
        } else if (declining > 0) {
            narrative = improving + " metric(s) improving (" + namesOf(trends, LearningAnalyticsTrend.Direction.IMPROVING)
                    + "), " + declining + " declining (" + namesOf(trends, LearningAnalyticsTrend.Direction.DECLINING) + ").";
        } else {
            narrative = "Performance is holding steady across tracked metrics.";
        }
        return new LearningTrendInsight(trends, narrative);
    }

    private static String namesOf(List<LearningAnalyticsTrend> trends, LearningAnalyticsTrend.Direction direction) {
        return trends.stream()
                .filter(t -> t.direction() == direction)
                .map(LearningAnalyticsTrend::metricName)
                .collect(Collectors.joining(", "));
    }
}
