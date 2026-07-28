package com.smart.tutor.educationalintelligence.mapper;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceDTO;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EducationalIntelligenceMapperTest {

    private final EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
            new EducationalIntelligenceValidator(),
            new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
            new EducationalSummaryBuilder());
    private final EducationalIntelligenceMapper mapper = new EducationalIntelligenceMapper();

    @Test
    void mapsEveryProfileFieldOntoTheDto() {
        Long studentId = 7L;
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        EducationalIntelligenceProfile profile = factory.build(studentId, context);

        EducationalIntelligenceDTO dto = mapper.toDto(profile);

        assertThat(dto.profileId()).isEqualTo(profile.profileId());
        assertThat(dto.studentId()).isEqualTo(profile.studentId());
        assertThat(dto.educationalScoreValue()).isEqualTo(profile.educationalScore().value());
        assertThat(dto.educationalScoreBand()).isEqualTo(profile.educationalScore().band());
        assertThat(dto.learningReadiness()).isEqualTo(profile.learningReadiness());
        assertThat(dto.headline()).isEqualTo(profile.profileSummary().headline());
        assertThat(dto.highlights()).isEqualTo(profile.profileSummary().highlights());
        assertThat(dto.sourceProfileIds()).isEqualTo(profile.metadata().sourceProfileIds());
    }
}
