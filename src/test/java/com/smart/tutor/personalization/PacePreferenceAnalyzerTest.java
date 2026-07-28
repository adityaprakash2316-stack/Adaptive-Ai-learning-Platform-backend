package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PacePreferenceAnalyzerTest {

    private final PacePreferenceAnalyzer analyzer = new PacePreferenceAnalyzer();

    private PersonalizationContext.InteractionSnapshot interaction(long responseTimeMillis) {
        return new PersonalizationContext.InteractionSnapshot("QUIZ", "CORRECT", 0.5, 0.5, 0.5, 0.5, 0.5, 1,
                responseTimeMillis, LocalDateTime.now());
    }

    private PersonalizationContext.TutorSessionSnapshot session(double completionPercentage) {
        return new PersonalizationContext.TutorSessionSnapshot("tutor-1", "COMPLETED", completionPercentage,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private PersonalizationContext context(List<PersonalizationContext.InteractionSnapshot> interactions,
                                            List<PersonalizationContext.TutorSessionSnapshot> sessions,
                                            double averageHintUsage, double averageAttempts) {
        return new PersonalizationContext(1L, "VISUAL", 0.5, 0.5, averageHintUsage, averageAttempts, 0.0, null,
                List.of(), List.of(), sessions, interactions, List.of(), List.of(), List.of(),
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void fastResponsesAndHighCompletionYieldFastPace() {
        List<PersonalizationContext.InteractionSnapshot> interactions = List.of(interaction(5000), interaction(5000));
        List<PersonalizationContext.TutorSessionSnapshot> sessions = List.of(session(100.0));

        PacePreferenceAnalyzer.Result result = analyzer.analyze(context(interactions, sessions, 0.0, 0.0));

        assertThat(result.pace()).isEqualTo(PacePreferenceAnalyzer.Pace.FAST);
    }

    @Test
    void slowResponsesHighHintUsageAndLowCompletionYieldSlowPace() {
        List<PersonalizationContext.InteractionSnapshot> interactions = List.of(interaction(55000), interaction(55000));
        List<PersonalizationContext.TutorSessionSnapshot> sessions = List.of(session(10.0));

        PacePreferenceAnalyzer.Result result = analyzer.analyze(context(interactions, sessions, 3.0, 3.0));

        assertThat(result.pace()).isEqualTo(PacePreferenceAnalyzer.Pace.SLOW);
    }

    @Test
    void noInteractionsOrSessionsYieldsLowConfidence() {
        PacePreferenceAnalyzer.Result result = analyzer.analyze(context(List.of(), List.of(), 0.0, 0.0));

        assertThat(result.confidence().value()).isEqualTo(0.2);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
