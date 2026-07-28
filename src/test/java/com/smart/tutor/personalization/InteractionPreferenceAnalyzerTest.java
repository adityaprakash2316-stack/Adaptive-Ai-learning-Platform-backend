package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InteractionPreferenceAnalyzerTest {

    private final InteractionPreferenceAnalyzer analyzer = new InteractionPreferenceAnalyzer();

    private PersonalizationContext.InteractionSnapshot interaction(String lessonType, double engagement,
                                                                    double participation, double confidence) {
        return new PersonalizationContext.InteractionSnapshot(lessonType, "CORRECT", 0.5, confidence, engagement,
                participation, 0.5, 1, 1000L, LocalDateTime.now());
    }

    private PersonalizationContext context(List<PersonalizationContext.InteractionSnapshot> interactions,
                                            double motivationScore, double persistenceScore) {
        return new PersonalizationContext(1L, "VISUAL", motivationScore, persistenceScore, 0.0, 0.0, 0.0, null,
                List.of(), List.of(), List.of(), interactions, List.of(), List.of(), List.of(),
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    @Test
    void highParticipationYieldsConversationalStyle() {
        List<PersonalizationContext.InteractionSnapshot> interactions = List.of(
                interaction("QUIZ", 0.5, 0.8, 0.5));

        InteractionPreferenceAnalyzer.Result result = analyzer.analyze(context(interactions, 0.5, 0.5));

        assertThat(result.interactionStyle()).isEqualTo(InteractionPreferenceAnalyzer.InteractionStyle.CONVERSATIONAL);
    }

    @Test
    void highConfidenceYieldsConciseExplanationStyle() {
        List<PersonalizationContext.InteractionSnapshot> interactions = List.of(
                interaction("QUIZ", 0.2, 0.2, 0.8));

        InteractionPreferenceAnalyzer.Result result = analyzer.analyze(context(interactions, 0.5, 0.5));

        assertThat(result.explanationStyle()).isEqualTo(InteractionPreferenceAnalyzer.ExplanationStyle.CONCISE);
    }

    @Test
    void highMotivationScoreYieldsIntrinsicMotivationPattern() {
        InteractionPreferenceAnalyzer.Result result = analyzer.analyze(context(List.of(), 0.8, 0.2));

        assertThat(result.motivationPattern()).isEqualTo(InteractionPreferenceAnalyzer.MotivationPattern.INTRINSIC);
    }

    @Test
    void lowMotivationAndPersistenceYieldsNeedsEncouragementPattern() {
        InteractionPreferenceAnalyzer.Result result = analyzer.analyze(context(List.of(), 0.2, 0.2));

        assertThat(result.motivationPattern())
                .isEqualTo(InteractionPreferenceAnalyzer.MotivationPattern.NEEDS_ENCOURAGEMENT);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
