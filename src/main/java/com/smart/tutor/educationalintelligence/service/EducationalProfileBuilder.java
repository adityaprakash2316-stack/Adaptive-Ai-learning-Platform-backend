package com.smart.tutor.educationalintelligence.service;

import com.smart.tutor.difficulty.DifficultyConfidence;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceMetadata;
import com.smart.tutor.educationalintelligence.model.EducationalScore;
import com.smart.tutor.educationalintelligence.model.LearningReadiness;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.personalization.PersonalizationConfidence;
import com.smart.tutor.recommendation.RecommendationConfidence;
import com.smart.tutor.reflection.ReflectionConfidence;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Derives the score/readiness/metadata fields of an {@link
 * com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile} from a context.
 * Delegates all combination arithmetic to {@link EducationalIntelligencePolicy} -- this class is
 * only responsible for assembling the result, not for deciding the rules.
 */
@Component
public class EducationalProfileBuilder {

    private static final List<String> DATA_SOURCES = List.of(
            "learningAnalytics", "personalization", "knowledgeGap", "recommendation", "difficulty",
            "learningPath", "reflection");

    private final EducationalIntelligencePolicy policy;

    public EducationalProfileBuilder(EducationalIntelligencePolicy policy) {
        this.policy = policy;
    }

    public EducationalScore buildScore(EducationalIntelligenceContext context) {
        return policy.computeEducationalScore(context);
    }

    public LearningReadiness buildReadiness(EducationalScore score, EducationalIntelligenceContext context) {
        return policy.deriveReadiness(score, context);
    }

    public EducationalIntelligenceMetadata buildMetadata(EducationalIntelligenceContext context) {
        Objects.requireNonNull(context, "context");

        Map<String, String> sourceProfileIds = new LinkedHashMap<>();
        sourceProfileIds.put("learningAnalytics", context.analyticsReport().analyticsId());
        sourceProfileIds.put("personalization", context.personalizationProfile().profileId());
        sourceProfileIds.put("knowledgeGap", context.knowledgeGapReport().gapId());
        sourceProfileIds.put("recommendation", context.recommendationResult().recommendationId());
        sourceProfileIds.put("difficulty", context.difficultyProfile().difficultyId());
        sourceProfileIds.put("learningPath", context.learningPathResult().learningPathId());
        sourceProfileIds.put("reflection", context.reflectionReport().reflectionId());

        double completeness = confidenceCompletenessRatio(context);

        return EducationalIntelligenceMetadata.of(DATA_SOURCES, sourceProfileIds, completeness);
    }

    private double confidenceCompletenessRatio(EducationalIntelligenceContext context) {
        long highConfidenceSignals = 0;
        long totalSignals = 5;

        if (context.personalizationProfile().confidenceScore().band() != PersonalizationConfidence.Band.LOW) {
            highConfidenceSignals++;
        }
        if (context.knowledgeGapReport().confidence().band() != KnowledgeGapConfidence.Band.LOW) {
            highConfidenceSignals++;
        }
        if (context.recommendationResult().confidence().band() != RecommendationConfidence.Band.LOW) {
            highConfidenceSignals++;
        }
        if (context.difficultyProfile().confidence().band() != DifficultyConfidence.Band.LOW) {
            highConfidenceSignals++;
        }
        if (context.reflectionReport().reflectionConfidence().band() != ReflectionConfidence.Band.LOW) {
            highConfidenceSignals++;
        }

        return (double) highConfidenceSignals / totalSignals;
    }
}
