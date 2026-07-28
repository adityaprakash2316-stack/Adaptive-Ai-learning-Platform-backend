package com.smart.tutor.personalization;

import com.smart.tutor.personalization.dto.PersonalizationDTO;
import org.springframework.stereotype.Component;

@Component
public class PersonalizationMapper {

    public PersonalizationDTO toDto(PersonalizationProfile profile) {
        return new PersonalizationDTO(
                profile.profileId(),
                profile.studentId(),
                profile.learningStyle(),
                profile.preferredPace(),
                profile.preferredSessionDurationMinutes(),
                profile.preferredDifficulty(),
                profile.preferredExplanationStyle(),
                profile.preferredExampleType(),
                profile.preferredRevisionFrequency(),
                profile.preferredAssessmentStyle(),
                profile.preferredInteractionStyle(),
                profile.motivationPattern(),
                profile.confidenceScore().value(),
                profile.confidenceScore().band(),
                profile.profileSummary().headline(),
                profile.profileSummary().highlights(),
                profile.preferences(),
                profile.insights(),
                profile.timestamp());
    }
}
