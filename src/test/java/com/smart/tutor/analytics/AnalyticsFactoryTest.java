package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnalyticsFactoryTest {

    private final AnalyticsFactory factory = new AnalyticsFactory();

    private LearningAnalyticsContext.BehaviorSnapshot behavior() {
        return new LearningAnalyticsContext.BehaviorSnapshot(0.5, 0.5, "ON_TRACK", LocalDateTime.now());
    }

    private LearningAnalyticsContext.InteractionSnapshot interaction() {
        return new LearningAnalyticsContext.InteractionSnapshot(0.5, 0.5, 0.5, 0.5, 0.5, "CORRECT", "QUIZ",
                LocalDateTime.now());
    }

    private LearningAnalyticsContext.AdaptationSnapshot adaptation() {
        return new LearningAnalyticsContext.AdaptationSnapshot("PROFICIENT", 0.5, List.of(), List.of(),
                LocalDateTime.now());
    }

    private LearningAnalyticsResult result() {
        LearningAnalyticsTrend trend = LearningAnalyticsTrend.of("metric", List.of(0.4, 0.6));
        LearningAnalyticsScore score = LearningAnalyticsScore.of(0.8);
        return new LearningAnalyticsResult(
                new LearningVelocityAnalyzer.Result(score, trend, 1.0),
                new MasteryProgressAnalyzer.Result(score, trend, Map.of("Loops", 0.3)),
                new EngagementAnalyzer.Result(score, trend, 1.0),
                new AccuracyAnalyzer.Result(score, trend, 1.0),
                new ConfidenceAnalyzer.Result(score, trend, 1.0),
                new RetentionAnalyzer.Result(score, trend, 0.0),
                Map.of("Loops", 0.3),
                List.of(LearningAnalyticsInsight.of(LearningAnalyticsInsight.Type.STRONGEST_TOPIC, "desc", "Loops")));
    }

    @Test
    void buildUsesBehaviorTimelineSizeForMasterySampleSizeWhenPresent() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(),
                List.of(), List.of(interaction()), List.of(), List.of(adaptation()), List.of(),
                List.of(behavior(), behavior()));
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());

        LearningAnalyticsReport report = factory.build(1L, context, outcome);

        assertThat(report.masteryStatistics().sampleSize()).isEqualTo(2);
        assertThat(report.engagementStatistics().sampleSize()).isEqualTo(1);
        assertThat(report.accuracyStatistics().sampleSize()).isEqualTo(1);
    }

    @Test
    void buildFallsBackToAdaptationCountForMasterySampleSizeWhenBehaviorTimelineEmpty() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(adaptation(), adaptation()), List.of(), List.of());
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());

        LearningAnalyticsReport report = factory.build(1L, context, outcome);

        assertThat(report.masteryStatistics().sampleSize()).isEqualTo(2);
    }

    @Test
    void buildProducesAllSixChartSeriesAndTrendEntries() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());

        LearningAnalyticsReport report = factory.build(1L, context, outcome);

        assertThat(report.chartsData().keySet()).containsExactlyInAnyOrder(
                "velocity", "mastery", "engagement", "accuracy", "confidence", "retention");
        assertThat(report.trendAnalysis()).hasSize(6);
    }

    @Test
    void buildStampsAnalyticsIdWithStudentIdPrefix() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(7L, "VISUAL", 0.5, 0.5, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());

        LearningAnalyticsReport report = factory.build(7L, context, outcome);

        assertThat(report.analyticsId()).startsWith("analytics-7-");
        assertThat(report.studentId()).isEqualTo(7L);
    }

    @Test
    void buildSummaryHighlightsIncludeAllFiveBandsAndInsightCount() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());

        LearningAnalyticsReport report = factory.build(1L, context, outcome);

        assertThat(report.learningSummary().highlights()).hasSize(6);
        assertThat(report.learningSummary().highlights()).anyMatch(h -> h.contains("1 insight(s) generated"));
    }

    @Test
    void buildRejectsNullArguments() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        LearningAnalyticsEngine.Outcome outcome = new LearningAnalyticsEngine.Outcome(result());

        assertThatThrownBy(() -> factory.build(null, context, outcome)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, null, outcome)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, context, null)).isInstanceOf(NullPointerException.class);
    }
}
