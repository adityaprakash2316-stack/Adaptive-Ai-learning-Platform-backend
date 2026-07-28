package com.smart.tutor.educationalintelligence.policy;

import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalScore;
import com.smart.tutor.educationalintelligence.model.LearningReadiness;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Encodes the rules for combining upstream signals into a single {@link EducationalScore} and
 * {@link LearningReadiness}. This is deliberately simple, transparent arithmetic (weighted
 * averages and threshold bands) -- explicitly NOT a model, and NOT inference. Its whole purpose is
 * to be an auditable, easily-explained policy that a human (or the downstream Python ML backend)
 * can read and reproduce, in contrast to a trained model's opaque weights.
 */
@Component
public class EducationalIntelligencePolicy {

    private static final double ANALYTICS_WEIGHT = 0.25;
    private static final double PERSONALIZATION_WEIGHT = 0.10;
    private static final double KNOWLEDGE_GAP_HEALTH_WEIGHT = 0.20;
    private static final double RECOMMENDATION_WEIGHT = 0.15;
    private static final double DIFFICULTY_WEIGHT = 0.10;
    private static final double REFLECTION_WEIGHT = 0.20;

    private static final double NOT_READY_UPPER_BOUND = 0.35;
    private static final double DEVELOPING_UPPER_BOUND = 0.60;
    private static final double READY_UPPER_BOUND = 0.80;

    public EducationalScore computeEducationalScore(EducationalIntelligenceContext context) {
        Objects.requireNonNull(context, "context");

        double knowledgeGapHealth = 1.0 - context.knowledgeGapReport().severity().value();

        double weighted =
                (context.analyticsReport().learningVelocity().value() * ANALYTICS_WEIGHT)
                + (context.personalizationProfile().confidenceScore().value() * PERSONALIZATION_WEIGHT)
                + (knowledgeGapHealth * KNOWLEDGE_GAP_HEALTH_WEIGHT)
                + (context.recommendationResult().score().value() * RECOMMENDATION_WEIGHT)
                + (context.difficultyProfile().challengeScore().value() * DIFFICULTY_WEIGHT)
                + (context.reflectionReport().reflectionScore().value() * REFLECTION_WEIGHT);

        return EducationalScore.of(weighted);
    }

    public LearningReadiness deriveReadiness(EducationalScore educationalScore, EducationalIntelligenceContext context) {
        Objects.requireNonNull(educationalScore, "educationalScore");
        Objects.requireNonNull(context, "context");

        LearningReadiness scoreBasedReadiness = readinessForScore(educationalScore.value());

        // Protective rule: severe, unresolved knowledge gaps cap readiness even if every other
        // signal looks strong, since building on missing foundations is exactly what the
        // Knowledge Gap Engine (11D) exists to warn against.
        if (context.knowledgeGapReport().severity().band() == KnowledgeGapScore.Band.HIGH
                && scoreBasedReadiness.ordinal() > LearningReadiness.DEVELOPING.ordinal()) {
            return LearningReadiness.DEVELOPING;
        }

        return scoreBasedReadiness;
    }

    private LearningReadiness readinessForScore(double value) {
        if (value < NOT_READY_UPPER_BOUND) {
            return LearningReadiness.NOT_READY;
        }
        if (value < DEVELOPING_UPPER_BOUND) {
            return LearningReadiness.DEVELOPING;
        }
        if (value < READY_UPPER_BOUND) {
            return LearningReadiness.READY;
        }
        return LearningReadiness.ADVANCED;
    }
}
