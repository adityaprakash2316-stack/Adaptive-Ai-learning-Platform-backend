package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class ConfidenceAnalyzerTest {

    private final ConfidenceAnalyzer analyzer = new ConfidenceAnalyzer(new LearningMetricCalculator());

    private LearningAnalyticsContext.InteractionSnapshot interaction(double confidence) {
        return new LearningAnalyticsContext.InteractionSnapshot(0.5, confidence, 0.5, 0.5, 0.5, "CORRECT", "QUIZ",
                LocalDateTime.now());
    }

    private LearningAnalyticsContext.DiagnosisSnapshot diagnosis(double confidenceOverall) {
        return new LearningAnalyticsContext.DiagnosisSnapshot("STRONG_RETENTION", "STABLE", "STEADY",
                confidenceOverall, LocalDateTime.now());
    }

    private LearningAnalyticsContext context(List<LearningAnalyticsContext.InteractionSnapshot> interactions,
                                              List<LearningAnalyticsContext.DiagnosisSnapshot> diagnoses) {
        return new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), List.of(), List.of(), interactions,
                List.of(), List.of(), diagnoses, List.of());
    }

    @Test
    void prefersInteractionConfidenceOverDiagnosisConfidenceWhenPresent() {
        List<LearningAnalyticsContext.InteractionSnapshot> interactions = List.of(interaction(0.4), interaction(0.8));
        List<LearningAnalyticsContext.DiagnosisSnapshot> diagnoses = List.of(diagnosis(0.1));

        ConfidenceAnalyzer.Result result = analyzer.analyze(context(interactions, diagnoses));

        assertThat(result.score().value()).isCloseTo(0.6, within(0.0001));
        assertThat(result.trend().metricName()).isEqualTo("confidence");
    }

    @Test
    void fallsBackToDiagnosisConfidenceWhenInteractionsEmpty() {
        List<LearningAnalyticsContext.DiagnosisSnapshot> diagnoses = List.of(diagnosis(0.3), diagnosis(0.7));

        ConfidenceAnalyzer.Result result = analyzer.analyze(context(List.of(), diagnoses));

        assertThat(result.score().value()).isCloseTo(0.5, within(0.0001));
    }

    @Test
    void emptyInputsYieldZeroConfidenceAndFullStability() {
        ConfidenceAnalyzer.Result result = analyzer.analyze(context(List.of(), List.of()));

        assertThat(result.score().value()).isZero();
        assertThat(result.stability()).isEqualTo(1.0);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
