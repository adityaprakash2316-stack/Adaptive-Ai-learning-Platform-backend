package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class LearningVelocityAnalyzerTest {

    private final LearningVelocityAnalyzer analyzer = new LearningVelocityAnalyzer(new LearningMetricCalculator());

    private LearningAnalyticsContext.TutorSessionSnapshot session() {
        return new LearningAnalyticsContext.TutorSessionSnapshot("tutor-1", "COMPLETED", 100.0,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private LearningAnalyticsContext.InteractionSnapshot interaction(double accuracy) {
        return new LearningAnalyticsContext.InteractionSnapshot(accuracy, 0.5, 0.5, 0.5, 0.5, "CORRECT",
                "QUIZ", LocalDateTime.now());
    }

    private LearningAnalyticsContext context(List<LearningAnalyticsContext.TutorSessionSnapshot> sessions,
                                              List<LearningAnalyticsContext.InteractionSnapshot> interactions) {
        return new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(), sessions, interactions,
                List.of(), List.of(), List.of(), List.of());
    }

    @Test
    void lowPaceAndStableAccuracyYieldsLowBand() {
        List<LearningAnalyticsContext.TutorSessionSnapshot> sessions = List.of(session(), session());
        List<LearningAnalyticsContext.InteractionSnapshot> interactions = List.of(
                interaction(0.8), interaction(0.8), interaction(0.8), interaction(0.8));

        LearningVelocityAnalyzer.Result result = analyzer.analyze(context(sessions, interactions));

        assertThat(result.interactionsPerSession()).isEqualTo(2.0);
        assertThat(result.trend().direction()).isEqualTo(LearningAnalyticsTrend.Direction.STABLE);
        assertThat(result.score().value()).isCloseTo(0.35, within(0.001));
        assertThat(result.score().band()).isEqualTo(LearningAnalyticsScore.Band.LOW);
    }

    @Test
    void improvingAccuracyWithZeroSessionsStillComputesVelocity() {
        List<LearningAnalyticsContext.InteractionSnapshot> interactions = List.of(
                interaction(0.5), interaction(0.9));

        LearningVelocityAnalyzer.Result result = analyzer.analyze(context(List.of(), interactions));

        assertThat(result.interactionsPerSession()).isZero();
        assertThat(result.trend().direction()).isEqualTo(LearningAnalyticsTrend.Direction.IMPROVING);
        assertThat(result.score().band()).isEqualTo(LearningAnalyticsScore.Band.MEDIUM);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
