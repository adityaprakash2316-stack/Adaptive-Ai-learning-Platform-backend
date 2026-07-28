package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.model.AnalyticsHistory;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SkillGrowthTrackerTest {

    private final SkillGrowthTracker tracker = new SkillGrowthTracker();

    @Test
    void computesImprovingGrowthFromOldestToNewestSnapshot() {
        AnalyticsHistory older = snapshot(0.4, LocalDateTime.now().minusDays(60));
        AnalyticsHistory newer = snapshot(0.7, LocalDateTime.now().minusDays(1));

        InsightsContext context = new InsightsContext(1L, InsightsTestFixtures.analyticsReport(),
                InsightsTestFixtures.learningPathResult(), InsightsTestFixtures.recommendationResult(),
                InsightsTestFixtures.personalizationProfile(), List.of(), Map.of(), Map.of(),
                List.of(older, newer));

        List<SkillGrowthInsight> result = tracker.analyze(context);

        SkillGrowthInsight mastery = result.stream().filter(r -> r.metricName().equals("mastery")).findFirst().orElseThrow();
        assertThat(mastery.baselineValue()).isEqualTo(0.4);
        assertThat(mastery.currentValue()).isEqualTo(0.7);
        assertThat(mastery.direction()).isEqualTo(LearningAnalyticsTrend.Direction.IMPROVING);
    }

    @Test
    void fallsBackToCurrentAnalyticsWhenNoHistory() {
        InsightsContext context = new InsightsContext(1L, InsightsTestFixtures.analyticsReport(),
                InsightsTestFixtures.learningPathResult(), InsightsTestFixtures.recommendationResult(),
                InsightsTestFixtures.personalizationProfile(), List.of(), Map.of(), Map.of(), List.of());

        List<SkillGrowthInsight> result = tracker.analyze(context);

        assertThat(result).hasSize(4);
        assertThat(result).allSatisfy(r -> assertThat(r.sampleSize()).isZero());
    }

    private static AnalyticsHistory snapshot(double masteryScore, LocalDateTime timestamp) {
        AnalyticsHistory history = new AnalyticsHistory();
        history.setMasteryScore(masteryScore);
        history.setEngagementScore(masteryScore);
        history.setAccuracyScore(masteryScore);
        history.setLearningVelocityValue(masteryScore);
        history.setGeneratedAt(timestamp);
        return history;
    }
}
