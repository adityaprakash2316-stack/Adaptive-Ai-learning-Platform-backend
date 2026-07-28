package com.smart.tutor.educationalintelligence.factory;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidationException;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EducationalIntelligenceFactoryTest {

    private final EducationalIntelligencePolicy policy = new EducationalIntelligencePolicy();
    private final EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
            new EducationalIntelligenceValidator(),
            new EducationalProfileBuilder(policy),
            new EducationalSummaryBuilder());

    @Test
    void buildsACompleteProfileFromAConsistentContext() {
        Long studentId = 42L;
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);

        EducationalIntelligenceProfile profile = factory.build(studentId, context);

        assertThat(profile.studentId()).isEqualTo(studentId);
        assertThat(profile.profileId()).contains(studentId.toString());
        assertThat(profile.learningAnalytics()).isEqualTo(context.analyticsReport());
        assertThat(profile.personalizationProfile()).isEqualTo(context.personalizationProfile());
        assertThat(profile.knowledgeGapProfile()).isEqualTo(context.knowledgeGapReport());
        assertThat(profile.recommendationSummary()).isEqualTo(context.recommendationResult().summary());
        assertThat(profile.difficultyProfile()).isEqualTo(context.difficultyProfile());
        assertThat(profile.learningPath()).isEqualTo(context.learningPathResult());
        assertThat(profile.reflectionSummary()).isEqualTo(context.reflectionReport().reflectionSummary());
        assertThat(profile.educationalScore().value()).isBetween(0.0, 1.0);
        assertThat(profile.learningReadiness()).isNotNull();
        assertThat(profile.metadata().dataSourcesUsed()).hasSize(7);
        assertThat(profile.metadata().sourceProfileIds()).containsKeys("learningAnalytics", "personalization",
                "knowledgeGap", "recommendation", "difficulty", "learningPath", "reflection");
        assertThat(profile.profileSummary().highlights()).isNotEmpty();
    }

    @Test
    void refusesToBuildFromAnInconsistentContext() {
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.mismatchedContext(1L, 2L);

        assertThatThrownBy(() -> factory.build(1L, context))
                .isInstanceOf(EducationalIntelligenceValidationException.class);
    }
}
