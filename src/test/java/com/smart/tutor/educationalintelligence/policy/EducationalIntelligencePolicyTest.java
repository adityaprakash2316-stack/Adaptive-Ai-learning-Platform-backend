package com.smart.tutor.educationalintelligence.policy;

import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalScore;
import com.smart.tutor.educationalintelligence.model.LearningReadiness;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EducationalIntelligencePolicyTest {

    private final EducationalIntelligencePolicy policy = new EducationalIntelligencePolicy();

    @Test
    void computesAScoreBetweenZeroAndOne() {
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(1L);

        EducationalScore score = policy.computeEducationalScore(context);

        assertThat(score.value()).isBetween(0.0, 1.0);
    }

    @Test
    void strongSignalsAcrossTheBoardProduceAdvancedReadiness() {
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(1L, 0.95, 0.05, 0.95, 0.95);

        EducationalScore score = policy.computeEducationalScore(context);
        LearningReadiness readiness = policy.deriveReadiness(score, context);

        assertThat(readiness).isEqualTo(LearningReadiness.ADVANCED);
    }

    @Test
    void weakSignalsAcrossTheBoardProduceNotReadyReadiness() {
        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(1L, 0.05, 0.95, 0.05, 0.05);

        EducationalScore score = policy.computeEducationalScore(context);
        LearningReadiness readiness = policy.deriveReadiness(score, context);

        assertThat(readiness).isEqualTo(LearningReadiness.NOT_READY);
    }

    @Test
    void severeKnowledgeGapsCapReadinessAtDevelopingEvenWithAStrongScore() {
        // Every other signal is maxed out, but knowledge gap severity is HIGH band (>= 0.75).
        EducationalIntelligenceContext context =
                EducationalIntelligenceTestFixtures.context(1L, 0.95, 0.9, 0.95, 0.95);

        EducationalScore score = policy.computeEducationalScore(context);
        LearningReadiness readiness = policy.deriveReadiness(score, context);

        assertThat(readiness).isEqualTo(LearningReadiness.DEVELOPING);
    }
}
