package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link LearningAnalyticsAnalyzer}, using the real sub-analyzers and calculator
 * (rather than mocks) so the insight-generation branching in
 * {@code LearningAnalyticsAnalyzer#buildInsights} is exercised against realistic data end to end.
 */
class LearningAnalyticsAnalyzerTest {

    private final LearningMetricCalculator calculator = new LearningMetricCalculator();
    private final LearningAnalyticsAnalyzer analyzer = new LearningAnalyticsAnalyzer(
            new LearningVelocityAnalyzer(calculator),
            new MasteryProgressAnalyzer(calculator),
            new EngagementAnalyzer(calculator),
            new AccuracyAnalyzer(calculator),
            new ConfidenceAnalyzer(calculator),
            new RetentionAnalyzer(calculator));

    private LearningAnalyticsContext.InteractionSnapshot interaction(int i) {
        return new LearningAnalyticsContext.InteractionSnapshot(0.9, 0.8, 0.9, 0.8, 0.9, "CORRECT", "QUIZ",
                LocalDateTime.now().plusMinutes(i));
    }

    private LearningAnalyticsContext.TutorSessionSnapshot session(int i) {
        return new LearningAnalyticsContext.TutorSessionSnapshot("tutor-" + i, "COMPLETED", 100.0,
                LocalDateTime.now().plusHours(i), LocalDateTime.now().plusHours(i).plusMinutes(30));
    }

    @Test
    void aggregatesAllSixAnalyzerResultsAndConceptMasteryFromMastery() {
        List<LearningAnalyticsContext.InteractionSnapshot> interactions =
                List.of(interaction(0), interaction(1), interaction(2));
        List<LearningAnalyticsContext.TutorSessionSnapshot> sessions =
                List.of(session(0), session(1), session(2));
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5,
                List.of("Recursion"), List.of("Loops"), sessions, interactions, List.of(), List.of(), List.of(),
                List.of());

        LearningAnalyticsResult result = analyzer.analyze(context);

        assertThat(result.conceptMastery()).isEqualTo(Map.of("Recursion", 0.8, "Loops", 0.3));
        assertThat(result.velocity()).isNotNull();
        assertThat(result.mastery()).isNotNull();
        assertThat(result.engagement()).isNotNull();
        assertThat(result.accuracy()).isNotNull();
        assertThat(result.confidence()).isNotNull();
        assertThat(result.retention()).isNotNull();
    }

    @Test
    void generatesStrongestAndWeakestTopicInsightsPerConcept() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5,
                List.of("Recursion", "Loops"), List.of("Pointers"), List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of());

        LearningAnalyticsResult result = analyzer.analyze(context);

        List<String> strongestConcepts = result.insights().stream()
                .filter(i -> i.type() == LearningAnalyticsInsight.Type.STRONGEST_TOPIC)
                .map(LearningAnalyticsInsight::relatedConcept)
                .toList();
        List<String> weakestConcepts = result.insights().stream()
                .filter(i -> i.type() == LearningAnalyticsInsight.Type.WEAKEST_TOPIC)
                .map(LearningAnalyticsInsight::relatedConcept)
                .toList();

        assertThat(strongestConcepts).containsExactly("Recursion", "Loops");
        assertThat(weakestConcepts).containsExactly("Pointers");
    }

    @Test
    void alwaysIncludesLongTermProgressAndLearningPatternSummaryInsights() {
        LearningAnalyticsContext context = new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());

        LearningAnalyticsResult result = analyzer.analyze(context);

        List<LearningAnalyticsInsight.Type> types = result.insights().stream()
                .map(LearningAnalyticsInsight::type)
                .toList();
        assertThat(types).contains(LearningAnalyticsInsight.Type.LONG_TERM_PROGRESS,
                LearningAnalyticsInsight.Type.LEARNING_PATTERN_SUMMARY);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
