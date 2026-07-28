package com.smart.tutor.frontend.assembler;

import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.dto.student.StudentSettingsDTO;
import com.smart.tutor.frontend.viewmodel.ProfileViewModel;
import com.smart.tutor.personalization.PersonalizationProfile;
import org.springframework.stereotype.Component;

@Component
public class ProfileAssembler {

    public ProfileViewModel assemble(StudentProfileDTO profile, PersonalizationProfile personalizationProfile) {
        StudentSettingsDTO settings = new StudentSettingsDTO(
                profile.studentId(),
                personalizationProfile.learningStyle(),
                personalizationProfile.preferredPace(),
                personalizationProfile.preferredSessionDurationMinutes(),
                personalizationProfile.preferredDifficulty(),
                personalizationProfile.preferredExplanationStyle(),
                personalizationProfile.preferredRevisionFrequency(),
                personalizationProfile.preferredInteractionStyle());

        return new ProfileViewModel(profile, settings);
    }
}
