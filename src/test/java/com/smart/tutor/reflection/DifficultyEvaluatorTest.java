package com.smart.tutor.reflection;

import com.smart.tutor.difficulty.DifficultyLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DifficultyEvaluatorTest {

    private final DifficultyEvaluator evaluator = new DifficultyEvaluator();

    private ReflectionContext withDifficultyAndAccuracy(DifficultyLevel level, double challengeValue,
                                                          double accuracy) {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        return new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                base.recommendationResult(), base.knowledgeGapReport(),
                ReflectionTestFixtures.difficultyProfile(1L, level, challengeValue, 0.6),
                base.learningPathResult(), base.tutorSessions(),
                List.of(ReflectionTestFixtures.interaction(accuracy, 0.5, LocalDateTime.now())),
                base.feedbackEntries(), base.adaptations(), base.studentProfile());
    }

    @Test
    void highDifficultyWithLowAccuracyIsFlaggedAsTooHard() {
        ReflectionContext context = withDifficultyAndAccuracy(DifficultyLevel.CHALLENGING, 0.9, 0.2);

        DifficultyEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.difficultyAppropriate()).isFalse();
        assertThat(result.matchScore().value()).isLessThan(0.5);
    }

    @Test
    void lowDifficultyWithHighAccuracyIsFlaggedAsTooEasy() {
        ReflectionContext context = withDifficultyAndAccuracy(DifficultyLevel.VERY_EASY, 0.1, 0.98);

        DifficultyEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.difficultyAppropriate()).isFalse();
    }

    @Test
    void moderateDifficultyWithModerateAccuracyIsAppropriate() {
        ReflectionContext context = withDifficultyAndAccuracy(DifficultyLevel.MODERATE, 0.55, 0.7);

        DifficultyEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.difficultyAppropriate()).isTrue();
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
