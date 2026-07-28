package com.smart.tutor.insights;

import com.smart.tutor.model.AnalyticsHistory;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class SkillGrowthTracker {

    private static final int WINDOW_DAYS = 90;

    public List<SkillGrowthInsight> analyze(InsightsContext context) {
        Objects.requireNonNull(context, "context");
        List<AnalyticsHistory> ordered = context.historicalSnapshots().stream()
                .sorted(Comparator.comparing(SkillGrowthTracker::timestampOf))
                .toList();

        if (ordered.isEmpty()) {
            return List.of(
                    SkillGrowthInsight.of("mastery", 0.0, context.analyticsReport().masteryStatistics().value(), WINDOW_DAYS, 0),
                    SkillGrowthInsight.of("engagement", 0.0, context.analyticsReport().engagementStatistics().value(), WINDOW_DAYS, 0),
                    SkillGrowthInsight.of("accuracy", 0.0, context.analyticsReport().accuracyStatistics().value(), WINDOW_DAYS, 0),
                    SkillGrowthInsight.of("learningVelocity", 0.0, context.analyticsReport().learningVelocity().value(), WINDOW_DAYS, 0)
            );
        }

        AnalyticsHistory baseline = ordered.get(0);
        AnalyticsHistory latest = ordered.get(ordered.size() - 1);
        int sampleSize = ordered.size();

        return List.of(
                SkillGrowthInsight.of("mastery", baseline.getMasteryScore(), latest.getMasteryScore(), WINDOW_DAYS, sampleSize),
                SkillGrowthInsight.of("engagement", baseline.getEngagementScore(), latest.getEngagementScore(), WINDOW_DAYS, sampleSize),
                SkillGrowthInsight.of("accuracy", baseline.getAccuracyScore(), latest.getAccuracyScore(), WINDOW_DAYS, sampleSize),
                SkillGrowthInsight.of("learningVelocity", baseline.getLearningVelocityValue(), latest.getLearningVelocityValue(), WINDOW_DAYS, sampleSize)
        );
    }

    private static java.time.LocalDateTime timestampOf(AnalyticsHistory h) {
        Optional<java.time.LocalDateTime> ts = Optional.ofNullable(h.getGeneratedAt()).or(() -> Optional.ofNullable(h.getCreatedAt()));
        return ts.orElse(java.time.LocalDateTime.MIN);
    }
}
