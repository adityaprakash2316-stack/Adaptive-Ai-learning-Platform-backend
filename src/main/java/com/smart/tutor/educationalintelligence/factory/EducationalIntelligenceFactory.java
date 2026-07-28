package com.smart.tutor.educationalintelligence.factory;

import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceMetadata;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceSummary;
import com.smart.tutor.educationalintelligence.model.EducationalScore;
import com.smart.tutor.educationalintelligence.model.LearningReadiness;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Turns a collected {@link EducationalIntelligenceContext} into the final, immutable {@link
 * EducationalIntelligenceProfile}. Does not perform ML inference and does not duplicate any
 * upstream engine's logic -- it validates consistency, then combines already-computed signals
 * using the {@link com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy}.
 */
@Component
public class EducationalIntelligenceFactory {

    private final EducationalIntelligenceValidator validator;
    private final EducationalProfileBuilder profileBuilder;
    private final EducationalSummaryBuilder summaryBuilder;

    public EducationalIntelligenceFactory(EducationalIntelligenceValidator validator,
                                           EducationalProfileBuilder profileBuilder,
                                           EducationalSummaryBuilder summaryBuilder) {
        this.validator = validator;
        this.profileBuilder = profileBuilder;
        this.summaryBuilder = summaryBuilder;
    }

    public EducationalIntelligenceProfile build(Long studentId, EducationalIntelligenceContext context) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(context, "context");

        validator.validate(context);

        EducationalScore educationalScore = profileBuilder.buildScore(context);
        LearningReadiness learningReadiness = profileBuilder.buildReadiness(educationalScore, context);
        EducationalIntelligenceMetadata metadata = profileBuilder.buildMetadata(context);
        EducationalIntelligenceSummary profileSummary =
                summaryBuilder.build(context, educationalScore, learningReadiness);

        String profileId = "educational-intelligence-" + studentId + "-" + System.currentTimeMillis();

        return EducationalIntelligenceProfile.of(
                profileId,
                studentId,
                context.analyticsReport(),
                context.personalizationProfile(),
                context.knowledgeGapReport(),
                context.recommendationResult().summary(),
                context.difficultyProfile(),
                context.learningPathResult(),
                context.reflectionReport().reflectionSummary(),
                educationalScore,
                learningReadiness,
                metadata,
                profileSummary);
    }
}
