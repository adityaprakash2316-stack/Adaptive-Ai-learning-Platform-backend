package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersonalizationAnalyzerTest {

    private final PersonalizationAnalyzer analyzer = new PersonalizationAnalyzer(
            new LearningStyleAnalyzer(),
            new StudyPatternAnalyzer(),
            new PacePreferenceAnalyzer(),
            new RevisionPreferenceAnalyzer(),
            new InteractionPreferenceAnalyzer());

    private PersonalizationContext context(LearningAnalyticsScore.Band masteryBand,
                                            LearningAnalyticsScore.Band accuracyBand) {
        return new PersonalizationContext(1L, "VISUAL", 0.5, 0.5, 0.0, 0.0, 0.0, null, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                masteryBand, LearningAnalyticsScore.Band.MEDIUM, accuracyBand, 0);
    }

    @Test
    void aggregatesAllFiveSubAnalyzerResults() {
        PersonalizationResult result = analyzer.analyze(context(LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.learningStyle()).isNotNull();
        assertThat(result.studyPattern()).isNotNull();
        assertThat(result.pace()).isNotNull();
        assertThat(result.revision()).isNotNull();
        assertThat(result.interaction()).isNotNull();
    }

    @Test
    void highMasteryAndAccuracyBandsYieldChallengingDifficulty() {
        PersonalizationResult result = analyzer.analyze(context(LearningAnalyticsScore.Band.HIGH,
                LearningAnalyticsScore.Band.HIGH));

        assertThat(result.preferredDifficulty()).isEqualTo(PersonalizationAnalyzer.Difficulty.CHALLENGING);
    }

    @Test
    void lowMasteryAndAccuracyBandsYieldFoundationalDifficulty() {
        PersonalizationResult result = analyzer.analyze(context(LearningAnalyticsScore.Band.LOW,
                LearningAnalyticsScore.Band.LOW));

        assertThat(result.preferredDifficulty()).isEqualTo(PersonalizationAnalyzer.Difficulty.FOUNDATIONAL);
    }

    @Test
    void mixedBandsYieldBalancedDifficulty() {
        PersonalizationResult result = analyzer.analyze(context(LearningAnalyticsScore.Band.HIGH,
                LearningAnalyticsScore.Band.LOW));

        assertThat(result.preferredDifficulty()).isEqualTo(PersonalizationAnalyzer.Difficulty.BALANCED);
    }

    @Test
    void producesTenPreferenceDimensions() {
        PersonalizationResult result = analyzer.analyze(context(LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.preferences()).hasSize(10);
        assertThat(result.preferences().stream().map(PersonalizationPreference::dimension).distinct().toList())
                .containsExactlyInAnyOrder(PersonalizationPreference.Dimension.values());
    }

    @Test
    void emptyHistoryStillProducesProfileConfidenceNoteInsight() {
        PersonalizationResult result = analyzer.analyze(context(LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM));

        assertThat(result.insights().stream().map(PersonalizationInsight::type))
                .contains(PersonalizationInsight.Type.PROFILE_CONFIDENCE_NOTE);
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
