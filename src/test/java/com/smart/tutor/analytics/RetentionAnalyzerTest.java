package com.smart.tutor.analytics;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class RetentionAnalyzerTest {

    private final RetentionAnalyzer analyzer = new RetentionAnalyzer(new LearningMetricCalculator());

    private LearningAnalyticsContext.DiagnosisSnapshot diagnosis(String retentionStatus) {
        return new LearningAnalyticsContext.DiagnosisSnapshot(retentionStatus, "STABLE", "STEADY", 0.5,
                LocalDateTime.now());
    }

    private LearningAnalyticsContext.TutorSessionSnapshot session(double completionPercentage) {
        return new LearningAnalyticsContext.TutorSessionSnapshot("tutor-1", "COMPLETED", completionPercentage,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private LearningAnalyticsContext.AdaptationSnapshot adaptation(List<String> improvementAreas) {
        return new LearningAnalyticsContext.AdaptationSnapshot("PROFICIENT", 0.5, List.of(), improvementAreas,
                LocalDateTime.now());
    }

    private LearningAnalyticsContext context(List<String> weakConcepts,
                                              List<LearningAnalyticsContext.DiagnosisSnapshot> diagnoses,
                                              List<LearningAnalyticsContext.TutorSessionSnapshot> sessions,
                                              List<LearningAnalyticsContext.AdaptationSnapshot> adaptations) {
        return new LearningAnalyticsContext(1L, "VISUAL", 0.5, 0.5, List.of(), weakConcepts, sessions, List.of(),
                List.of(), adaptations, diagnoses, List.of());
    }

    @Test
    void combinesRetentionRateAndRevisionFrequency() {
        List<LearningAnalyticsContext.DiagnosisSnapshot> diagnoses =
                List.of(diagnosis("STRONG_RETENTION"), diagnosis("WEAK_RETENTION"));
        List<String> weakConcepts = List.of("Loops", "Recursion");
        List<LearningAnalyticsContext.AdaptationSnapshot> adaptations =
                List.of(adaptation(List.of("Loops")));

        RetentionAnalyzer.Result result = analyzer.analyze(context(weakConcepts, diagnoses, List.of(), adaptations));

        assertThat(result.revisionFrequency()).isCloseTo(0.5, within(0.0001));
        assertThat(result.score().value()).isCloseTo(0.5, within(0.0001));
        assertThat(result.score().band()).isEqualTo(LearningAnalyticsScore.Band.MEDIUM);
    }

    @Test
    void retentionStatusMatchIsCaseInsensitiveAndNullSafe() {
        List<LearningAnalyticsContext.DiagnosisSnapshot> diagnoses =
                List.of(diagnosis("strong_retention"), diagnosis(null));

        RetentionAnalyzer.Result result = analyzer.analyze(context(List.of(), diagnoses, List.of(), List.of()));

        assertThat(result.score().value()).isCloseTo(0.7, within(0.0001));
    }

    @Test
    void emptyDiagnosesAndWeakConceptsYieldMediumBaseline() {
        RetentionAnalyzer.Result result = analyzer.analyze(context(List.of(), List.of(), List.of(), List.of()));

        assertThat(result.revisionFrequency()).isZero();
        assertThat(result.score().value()).isCloseTo(0.4, within(0.0001));
    }

    @Test
    void usesTutorSessionCompletionPercentagesForTrend() {
        List<LearningAnalyticsContext.TutorSessionSnapshot> sessions = List.of(session(50.0), session(100.0));

        RetentionAnalyzer.Result result = analyzer.analyze(context(List.of(), List.of(), sessions, List.of()));

        assertThat(result.trend().metricName()).isEqualTo("retention");
        assertThat(result.trend().dataPoints()).containsExactly(0.5, 1.0);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
