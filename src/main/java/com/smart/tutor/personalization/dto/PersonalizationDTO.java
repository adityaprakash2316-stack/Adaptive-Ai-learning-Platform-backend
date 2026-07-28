package com.smart.tutor.personalization.dto;

import com.smart.tutor.personalization.PersonalizationConfidence;
import com.smart.tutor.personalization.PersonalizationInsight;
import com.smart.tutor.personalization.PersonalizationPreference;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record PersonalizationDTO(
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
        double confidenceValue,
        PersonalizationConfidence.Band confidenceBand,
        String headline,
        List<String> highlights,
        List<PersonalizationPreference> preferences,
        List<PersonalizationInsight> insights,
        LocalDateTime timestamp) {

    public PersonalizationDTO {
        Objects.requireNonNull(profileId, "profileId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(learningStyle, "learningStyle");
        Objects.requireNonNull(confidenceBand, "confidenceBand");
        Objects.requireNonNull(headline, "headline");
        Objects.requireNonNull(timestamp, "timestamp");
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
        preferences = preferences == null ? List.of() : List.copyOf(preferences);
        insights = insights == null ? List.of() : List.copyOf(insights);
    }
}
