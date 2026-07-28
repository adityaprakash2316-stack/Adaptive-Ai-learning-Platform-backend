package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsTrend;

import java.util.List;
import java.util.Objects;

/**
 * Learning Trend Analysis (Learning Insights Engine).
 *
 * <p>A thin, narrated wrapper around {@code LearningAnalyticsReport#trendAnalysis()} -- this
 * package does not recompute trend direction/magnitude itself (that math already lives in
 * {@code LearningAnalyticsTrend#of}); it only adds a plain-English headline so the personalized
 * report and teacher dashboard don't have to re-derive one from raw enum values.
 */
public record LearningTrendInsight(List<LearningAnalyticsTrend> trends, String narrative) {

    public LearningTrendInsight {
        trends = trends == null ? List.of() : List.copyOf(trends);
        Objects.requireNonNull(narrative, "narrative");
    }
}
