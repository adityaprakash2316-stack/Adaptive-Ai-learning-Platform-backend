package com.smart.tutor.personalization;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class PersonalizationMetricsTest {

    private final PersonalizationMetrics metrics = new PersonalizationMetrics();

    private PersonalizationResult result(double confidenceValue, int preferenceCount, int insightCount) {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(confidenceValue);
        List<PersonalizationPreference> preferences = List.of(PersonalizationPreference.of(
                PersonalizationPreference.Dimension.PACE, "MODERATE", confidence, "rationale"))
                .subList(0, Math.min(1, preferenceCount));
        return new PersonalizationResult(
                new LearningStyleAnalyzer.Result(LearningStyleAnalyzer.Style.VISUAL, confidence, Map.of()),
                new StudyPatternAnalyzer.Result(StudyPatternAnalyzer.TimeOfDay.MORNING, 3.0, 25.0, 0.7, Map.of(), StudyPatternAnalyzer.TimeOfDay.MORNING, confidence),
                new PacePreferenceAnalyzer.Result(PacePreferenceAnalyzer.Pace.MODERATE, confidence, 0.5),
                new RevisionPreferenceAnalyzer.Result(RevisionPreferenceAnalyzer.RevisionFrequency.WEEKLY,
                        confidence, 100.0),
                new InteractionPreferenceAnalyzer.Result(InteractionPreferenceAnalyzer.InteractionStyle.PRACTICE_DRIVEN,
                        InteractionPreferenceAnalyzer.ExplanationStyle.DETAILED,
                        InteractionPreferenceAnalyzer.AssessmentStyle.QUIZ_BASED,
                        InteractionPreferenceAnalyzer.MotivationPattern.GOAL_ORIENTED, confidence, Map.of()),
                PersonalizationAnalyzer.Difficulty.BALANCED, preferences,
                insightCount == 0 ? List.of() : List.of(PersonalizationInsight.of(
                        PersonalizationInsight.Type.PREFERRED_PACE, "desc", null)));
    }

    @Test
    void snapshotReturnsZeroedValuesBeforeAnyRecordCall() {
        PersonalizationMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalProfilesGenerated()).isZero();
        assertThat(snapshot.averageConfidence()).isZero();
    }

    @Test
    void recordProfileGeneratedAccumulatesTotalsAndAverages() {
        metrics.recordProfileGenerated(result(0.8, 1, 1));
        metrics.recordProfileGenerated(result(0.4, 1, 0));

        PersonalizationMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalProfilesGenerated()).isEqualTo(2);
        assertThat(snapshot.averageConfidence()).isCloseTo(0.6, within(0.001));
        assertThat(snapshot.totalPreferencesGenerated()).isEqualTo(2);
        assertThat(snapshot.totalInsightsGenerated()).isEqualTo(1);
    }
}
