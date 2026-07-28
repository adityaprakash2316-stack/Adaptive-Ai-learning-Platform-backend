package com.smart.tutor.reflection;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningEffectivenessEvaluatorTest {

    private final LearningEffectivenessEvaluator evaluator = new LearningEffectivenessEvaluator();

    private ReflectionContext withProfileTrends(double masteryTrend, double confidenceTrend) {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        return new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                base.recommendationResult(), base.knowledgeGapReport(), base.difficultyProfile(),
                base.learningPathResult(), base.tutorSessions(), base.interactions(), base.feedbackEntries(),
                base.adaptations(), ReflectionTestFixtures.studentProfile(masteryTrend, confidenceTrend));
    }

    @Test
    void positiveTrendsYieldHighEffectiveness() {
        ReflectionContext context = withProfileTrends(0.4, 0.4);

        LearningEffectivenessEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.knowledgeGrowth()).isGreaterThan(0.5);
        assertThat(result.confidenceGrowth()).isGreaterThan(0.5);
    }

    @Test
    void negativeTrendsYieldLowGrowthSignals() {
        ReflectionContext context = withProfileTrends(-0.4, -0.4);

        LearningEffectivenessEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.knowledgeGrowth()).isLessThan(0.5);
        assertThat(result.confidenceGrowth()).isLessThan(0.5);
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
