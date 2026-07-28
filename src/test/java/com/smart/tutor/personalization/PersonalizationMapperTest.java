package com.smart.tutor.personalization;

import com.smart.tutor.personalization.dto.PersonalizationDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PersonalizationMapperTest {

    private final PersonalizationMapper mapper = new PersonalizationMapper();

    @Test
    void toDtoCopiesAllProfileFields() {
        PersonalizationConfidence confidence = PersonalizationConfidence.of(0.8);
        PersonalizationSummary summary = PersonalizationSummary.of("Headline", List.of("Highlight"));
        PersonalizationProfile profile = PersonalizationProfile.of("personalization-1-100", 1L, "VISUAL",
                "MODERATE", 25, "BALANCED", "DETAILED", "VISUAL", "WEEKLY", "QUIZ_BASED", "PRACTICE_DRIVEN",
                "GOAL_ORIENTED", confidence, List.of(), List.of(), summary);

        PersonalizationDTO dto = mapper.toDto(profile);

        assertThat(dto.profileId()).isEqualTo("personalization-1-100");
        assertThat(dto.studentId()).isEqualTo(1L);
        assertThat(dto.learningStyle()).isEqualTo("VISUAL");
        assertThat(dto.preferredPace()).isEqualTo("MODERATE");
        assertThat(dto.preferredSessionDurationMinutes()).isEqualTo(25);
        assertThat(dto.preferredDifficulty()).isEqualTo("BALANCED");
        assertThat(dto.preferredExplanationStyle()).isEqualTo("DETAILED");
        assertThat(dto.preferredRevisionFrequency()).isEqualTo("WEEKLY");
        assertThat(dto.preferredAssessmentStyle()).isEqualTo("QUIZ_BASED");
        assertThat(dto.preferredInteractionStyle()).isEqualTo("PRACTICE_DRIVEN");
        assertThat(dto.motivationPattern()).isEqualTo("GOAL_ORIENTED");
        assertThat(dto.confidenceValue()).isEqualTo(0.8);
        assertThat(dto.confidenceBand()).isEqualTo(PersonalizationConfidence.Band.HIGH);
        assertThat(dto.headline()).isEqualTo("Headline");
        assertThat(dto.highlights()).containsExactly("Highlight");
    }
}
