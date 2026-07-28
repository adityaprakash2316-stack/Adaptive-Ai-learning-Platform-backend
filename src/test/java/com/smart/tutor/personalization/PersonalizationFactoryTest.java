package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersonalizationFactoryTest {

    private final PersonalizationFactory factory = new PersonalizationFactory();

    private PersonalizationContext context(Long studentId) {
        return new PersonalizationContext(studentId, "VISUAL", 0.5, 0.5, 0.0, 0.0, 0.0, null, List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), List.of(), LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsScore.Band.MEDIUM, 0);
    }

    private PersonalizationResult result(double confidenceValue) {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(confidenceValue);
        LearningStyleAnalyzer.Result learningStyle = new LearningStyleAnalyzer.Result(
                LearningStyleAnalyzer.Style.VISUAL, confidence, Map.of());
        StudyPatternAnalyzer.Result studyPattern = new StudyPatternAnalyzer.Result(
                StudyPatternAnalyzer.TimeOfDay.MORNING, 3.0, 25.0, 0.7, Map.of(), StudyPatternAnalyzer.TimeOfDay.MORNING, confidence);
        PacePreferenceAnalyzer.Result pace = new PacePreferenceAnalyzer.Result(
                PacePreferenceAnalyzer.Pace.MODERATE, confidence, 0.5);
        RevisionPreferenceAnalyzer.Result revision = new RevisionPreferenceAnalyzer.Result(
                RevisionPreferenceAnalyzer.RevisionFrequency.WEEKLY, confidence, 100.0);
        InteractionPreferenceAnalyzer.Result interaction = new InteractionPreferenceAnalyzer.Result(
                InteractionPreferenceAnalyzer.InteractionStyle.PRACTICE_DRIVEN,
                InteractionPreferenceAnalyzer.ExplanationStyle.DETAILED,
                InteractionPreferenceAnalyzer.AssessmentStyle.QUIZ_BASED,
                InteractionPreferenceAnalyzer.MotivationPattern.GOAL_ORIENTED, confidence, Map.of());

        return new PersonalizationResult(learningStyle, studyPattern, pace, revision, interaction,
                PersonalizationAnalyzer.Difficulty.BALANCED, List.of(), List.of());
    }

    @Test
    void buildStampsProfileIdWithStudentIdPrefix() {
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result(0.6));

        PersonalizationProfile profile = factory.build(7L, context(7L), outcome);

        assertThat(profile.profileId()).startsWith("personalization-7-");
        assertThat(profile.studentId()).isEqualTo(7L);
    }

    @Test
    void buildMapsEachSubAnalyzerFieldOntoProfile() {
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result(0.6));

        PersonalizationProfile profile = factory.build(1L, context(1L), outcome);

        assertThat(profile.learningStyle()).isEqualTo("VISUAL");
        assertThat(profile.preferredPace()).isEqualTo("MODERATE");
        assertThat(profile.preferredSessionDurationMinutes()).isEqualTo(25);
        assertThat(profile.preferredDifficulty()).isEqualTo("BALANCED");
        assertThat(profile.preferredExplanationStyle()).isEqualTo("DETAILED");
        assertThat(profile.preferredExampleType()).isEqualTo("VISUAL");
        assertThat(profile.preferredRevisionFrequency()).isEqualTo("WEEKLY");
        assertThat(profile.preferredAssessmentStyle()).isEqualTo("QUIZ_BASED");
        assertThat(profile.preferredInteractionStyle()).isEqualTo("PRACTICE_DRIVEN");
        assertThat(profile.motivationPattern()).isEqualTo("GOAL_ORIENTED");
    }

    @Test
    void buildAveragesAllFiveSubAnalyzerConfidencesIntoOverallConfidence() {
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result(0.6));

        PersonalizationProfile profile = factory.build(1L, context(1L), outcome);

        assertThat(profile.confidenceScore().value()).isCloseTo(0.6, org.assertj.core.api.Assertions.within(0.001));
    }

    @Test
    void buildSummaryHighlightsIncludeAllSixHighlights() {
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result(0.6));

        PersonalizationProfile profile = factory.build(1L, context(1L), outcome);

        assertThat(profile.profileSummary().highlights()).hasSize(6);
    }

    @Test
    void buildRejectsNullArguments() {
        PersonalizationEngine.Outcome outcome = new PersonalizationEngine.Outcome(result(0.6));
        PersonalizationContext context = context(1L);

        assertThatThrownBy(() -> factory.build(null, context, outcome)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, null, outcome)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, context, null)).isInstanceOf(NullPointerException.class);
    }
}
