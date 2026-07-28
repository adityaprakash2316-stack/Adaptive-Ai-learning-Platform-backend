package com.smart.tutor.educationalintelligence.mapper;

import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceDTO;
import com.smart.tutor.educationalintelligence.dto.EducationalIntelligenceSummaryDTO;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSummary;
import org.springframework.stereotype.Component;

@Component
public class EducationalIntelligenceMapper {

    public EducationalIntelligenceDTO toDto(EducationalIntelligenceProfile profile) {
        return new EducationalIntelligenceDTO(
                profile.profileId(),
                profile.studentId(),
                profile.learningAnalytics(),
                profile.personalizationProfile(),
                profile.knowledgeGapProfile(),
                profile.recommendationSummary(),
                profile.difficultyProfile(),
                profile.learningPath(),
                profile.reflectionSummary(),
                profile.educationalScore().value(),
                profile.educationalScore().band(),
                profile.learningReadiness(),
                profile.metadata().dataSourcesUsed(),
                profile.metadata().sourceProfileIds(),
                profile.metadata().confidenceCompletenessRatio(),
                profile.profileSummary().headline(),
                profile.profileSummary().highlights(),
                profile.timestamp());
    }

    public EducationalIntelligenceSummaryDTO toSummaryDto(Long studentId, EducationalIntelligenceSummary summary) {
        return new EducationalIntelligenceSummaryDTO(studentId, summary.headline(), summary.highlights());
    }
}
