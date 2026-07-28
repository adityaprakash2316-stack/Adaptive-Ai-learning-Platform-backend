package com.smart.tutor.reflection;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StudentProgressEvaluatorTest {

    private final StudentProgressEvaluator evaluator = new StudentProgressEvaluator();

    @Test
    void increasingEngagementYieldsPositiveEngagementGrowth() {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        ReflectionContext context = new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                base.recommendationResult(), base.knowledgeGapReport(), base.difficultyProfile(),
                base.learningPathResult(), base.tutorSessions(),
                List.of(ReflectionTestFixtures.interaction(0.5, 0.2, LocalDateTime.now().minusDays(5)),
                        ReflectionTestFixtures.interaction(0.5, 0.9, LocalDateTime.now().minusDays(1))),
                base.feedbackEntries(), base.adaptations(), base.studentProfile());

        StudentProgressEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.engagementGrowth()).isGreaterThan(0.0);
    }

    @Test
    void emptyInteractionsAndSessionsStillProduceAResult() {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        ReflectionContext context = new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                base.recommendationResult(), base.knowledgeGapReport(), base.difficultyProfile(),
                base.learningPathResult(), List.of(), List.of(), base.feedbackEntries(), base.adaptations(),
                base.studentProfile());

        StudentProgressEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.progressScore()).isNotNull();
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
