package com.smart.tutor.personalization;

import java.util.List;
import java.util.Objects;

public record PersonalizationResult(
        LearningStyleAnalyzer.Result learningStyle,
        StudyPatternAnalyzer.Result studyPattern,
        PacePreferenceAnalyzer.Result pace,
        RevisionPreferenceAnalyzer.Result revision,
        InteractionPreferenceAnalyzer.Result interaction,
        PersonalizationAnalyzer.Difficulty preferredDifficulty,
        List<PersonalizationPreference> preferences,
        List<PersonalizationInsight> insights) {

    public PersonalizationResult {
        Objects.requireNonNull(learningStyle, "learningStyle");
        Objects.requireNonNull(studyPattern, "studyPattern");
        Objects.requireNonNull(pace, "pace");
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(interaction, "interaction");
        Objects.requireNonNull(preferredDifficulty, "preferredDifficulty");
        preferences = preferences == null ? List.of() : List.copyOf(preferences);
        insights = insights == null ? List.of() : List.copyOf(insights);
    }
}
