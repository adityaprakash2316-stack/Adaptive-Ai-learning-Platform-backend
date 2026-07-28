package com.smart.tutor.personalization;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record PersonalizationProfile(
        String profileId,
        Long studentId,
        String learningStyle,
        String preferredPace,
        int preferredSessionDurationMinutes,
        String preferredDifficulty,
        String preferredExplanationStyle,
        String preferredExampleType,
        String preferredRevisionFrequency,
        String preferredAssessmentStyle,
        String preferredInteractionStyle,
        String motivationPattern,
        PersonalizationConfidence confidenceScore,
        List<PersonalizationPreference> preferences,
        List<PersonalizationInsight> insights,
        PersonalizationSummary profileSummary,
        LocalDateTime timestamp) {

    public PersonalizationProfile {
        Objects.requireNonNull(profileId, "profileId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(learningStyle, "learningStyle");
        Objects.requireNonNull(preferredPace, "preferredPace");
        Objects.requireNonNull(preferredDifficulty, "preferredDifficulty");
        Objects.requireNonNull(preferredExplanationStyle, "preferredExplanationStyle");
        Objects.requireNonNull(preferredExampleType, "preferredExampleType");
        Objects.requireNonNull(preferredRevisionFrequency, "preferredRevisionFrequency");
        Objects.requireNonNull(preferredAssessmentStyle, "preferredAssessmentStyle");
        Objects.requireNonNull(preferredInteractionStyle, "preferredInteractionStyle");
        Objects.requireNonNull(motivationPattern, "motivationPattern");
        Objects.requireNonNull(confidenceScore, "confidenceScore");
        Objects.requireNonNull(profileSummary, "profileSummary");
        Objects.requireNonNull(timestamp, "timestamp");
        preferences = preferences == null ? List.of() : List.copyOf(preferences);
        insights = insights == null ? List.of() : List.copyOf(insights);
    }

    public static PersonalizationProfile of(String profileId, Long studentId, String learningStyle,
                                             String preferredPace, int preferredSessionDurationMinutes,
                                             String preferredDifficulty, String preferredExplanationStyle,
                                             String preferredExampleType, String preferredRevisionFrequency,
                                             String preferredAssessmentStyle, String preferredInteractionStyle,
                                             String motivationPattern, PersonalizationConfidence confidenceScore,
                                             List<PersonalizationPreference> preferences,
                                             List<PersonalizationInsight> insights,
                                             PersonalizationSummary profileSummary) {
        return new PersonalizationProfile(profileId, studentId, learningStyle, preferredPace,
                preferredSessionDurationMinutes, preferredDifficulty, preferredExplanationStyle,
                preferredExampleType, preferredRevisionFrequency, preferredAssessmentStyle,
                preferredInteractionStyle, motivationPattern, confidenceScore, preferences, insights,
                profileSummary, LocalDateTime.now());
    }
}
