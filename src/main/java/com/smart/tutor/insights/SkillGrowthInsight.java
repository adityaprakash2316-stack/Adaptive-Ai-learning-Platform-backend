package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsTrend;

import java.util.Objects;

/**
 * Skill Growth Tracking (Learning Insights Engine).
 *
 * <p>How much a single headline metric (mastery, engagement, accuracy, learning velocity) has
 * moved between the oldest and newest {@code AnalyticsHistory} snapshot available for the
 * student, over the given sample window. Growth is a plain delta ({@code currentValue -
 * baselineValue}), banded through the same +/-0.05 thresholds {@code LearningAnalyticsTrend}
 * already uses so "improving/stable/declining" means the same thing everywhere in the platform.
 */
public record SkillGrowthInsight(String metricName, double baselineValue, double currentValue, double growth,
                                  LearningAnalyticsTrend.Direction direction, int sampleWindowDays, int sampleSize) {

    public SkillGrowthInsight {
        Objects.requireNonNull(metricName, "metricName");
        Objects.requireNonNull(direction, "direction");
    }

    public static SkillGrowthInsight of(String metricName, double baselineValue, double currentValue,
                                         int sampleWindowDays, int sampleSize) {
        double growth = currentValue - baselineValue;
        LearningAnalyticsTrend.Direction direction = growth > 0.05 ? LearningAnalyticsTrend.Direction.IMPROVING
                : growth < -0.05 ? LearningAnalyticsTrend.Direction.DECLINING
                : LearningAnalyticsTrend.Direction.STABLE;
        return new SkillGrowthInsight(metricName, baselineValue, currentValue, growth, direction, sampleWindowDays,
                sampleSize);
    }
}
