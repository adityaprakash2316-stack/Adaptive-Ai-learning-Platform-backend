package com.smart.tutor.reflection;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecommendationEvaluatorTest {

    private final RecommendationEvaluator evaluator = new RecommendationEvaluator();

    @Test
    void improvingPerformanceTrendYieldsRecommendationsHelpedTrue() {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        ReflectionContext context = new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                ReflectionTestFixtures.recommendationResult(1L, 0.7, 0.7), base.knowledgeGapReport(),
                base.difficultyProfile(), base.learningPathResult(), base.tutorSessions(),
                base.interactions(),
                List.of(ReflectionTestFixtures.feedback(0.3, LocalDateTime.now().minusDays(5)),
                        ReflectionTestFixtures.feedback(0.9, LocalDateTime.now().minusDays(1))),
                base.adaptations(), base.studentProfile());

        RecommendationEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.recommendationsHelped()).isTrue();
        assertThat(result.effectiveness().value()).isGreaterThan(0.5);
    }

    @Test
    void decliningPerformanceTrendYieldsRecommendationsHelpedFalse() {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        ReflectionContext context = new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                base.recommendationResult(), base.knowledgeGapReport(), base.difficultyProfile(),
                base.learningPathResult(), base.tutorSessions(), base.interactions(),
                List.of(ReflectionTestFixtures.feedback(0.9, LocalDateTime.now().minusDays(5)),
                        ReflectionTestFixtures.feedback(0.3, LocalDateTime.now().minusDays(1))),
                base.adaptations(), base.studentProfile());

        RecommendationEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.recommendationsHelped()).isFalse();
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
