package com.smart.tutor.analytics;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Analytics Factory (Chapter 11A -- Learning Analytics Engine).
 *
 * <p>Builds the terminal {@link LearningAnalyticsReport} from a {@link LearningAnalyticsContext}
 * and a {@link LearningAnalyticsEngine.Outcome}, mirroring {@code AdaptationFactory}'s role as
 * the class that stamps an ID and assembles the outward-facing result. This is also where {@link
 * LearningAnalyticsSummary} gets built -- {@code LearningAnalyticsManager} has no updaters to
 * coordinate a summary from (unlike {@code AdaptationManager}), so summary-building is pushed out
 * here instead, next to the rest of report assembly.
 *
 * <p>{@link LearningAnalyticsReport} only carries {@code LearningStatistics} slots for mastery,
 * engagement, and accuracy per the brief's literal OUTPUT list -- confidence and retention are
 * folded into {@code trendAnalysis}, {@code chartsData}, and the summary highlights instead of
 * being silently dropped.
 */
@Component
public class AnalyticsFactory {

    public LearningAnalyticsReport build(Long studentId, LearningAnalyticsContext context,
                                          LearningAnalyticsEngine.Outcome outcome) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        LearningAnalyticsResult result = outcome.result();
        String analyticsId = "analytics-" + studentId + "-" + System.currentTimeMillis();

        int masterySampleSize = context.behaviorTimeline().isEmpty()
                ? context.adaptations().size() : context.behaviorTimeline().size();

        LearningStatistics masteryStatistics = LearningStatistics.of("mastery", result.mastery().score(),
                result.mastery().trend(), masterySampleSize);
        LearningStatistics engagementStatistics = LearningStatistics.of("engagement", result.engagement().score(),
                result.engagement().trend(), context.interactions().size());
        LearningStatistics accuracyStatistics = LearningStatistics.of("accuracy", result.accuracy().score(),
                result.accuracy().trend(), context.interactions().size());

        List<LearningAnalyticsTrend> trendAnalysis = List.of(
                result.velocity().trend(),
                result.mastery().trend(),
                result.engagement().trend(),
                result.accuracy().trend(),
                result.confidence().trend(),
                result.retention().trend());

        Map<String, List<Double>> chartsData = new LinkedHashMap<>();
        chartsData.put("velocity", result.velocity().trend().dataPoints());
        chartsData.put("mastery", result.mastery().trend().dataPoints());
        chartsData.put("engagement", result.engagement().trend().dataPoints());
        chartsData.put("accuracy", result.accuracy().trend().dataPoints());
        chartsData.put("confidence", result.confidence().trend().dataPoints());
        chartsData.put("retention", result.retention().trend().dataPoints());

        LearningAnalyticsSummary summary = buildSummary(context, result);

        return LearningAnalyticsReport.of(analyticsId, studentId, summary, masteryStatistics, engagementStatistics,
                accuracyStatistics, result.velocity().score(), trendAnalysis, result.insights(), chartsData);
    }

    private LearningAnalyticsSummary buildSummary(LearningAnalyticsContext context, LearningAnalyticsResult result) {
        String headline = "Learning analytics for student " + context.studentId() + " based on "
                + context.tutorSessions().size() + " session(s) and " + context.interactions().size()
                + " interaction(s).";

        List<String> highlights = new ArrayList<>();
        highlights.add("Mastery: " + result.mastery().score().band());
        highlights.add("Engagement: " + result.engagement().score().band());
        highlights.add("Accuracy: " + result.accuracy().score().band());
        highlights.add("Confidence: " + result.confidence().score().band());
        highlights.add("Retention: " + result.retention().score().band());
        highlights.add(result.insights().size() + " insight(s) generated");

        return LearningAnalyticsSummary.of(headline, highlights);
    }
}
