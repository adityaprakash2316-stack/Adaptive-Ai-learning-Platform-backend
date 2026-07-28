package com.smart.tutor.reflection;

import com.smart.tutor.learningpath.LearningGoalStatus;
import com.smart.tutor.learningpath.LearningGoalProgress;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningPathEvaluatorTest {

    private final LearningPathEvaluator evaluator = new LearningPathEvaluator();

    private ReflectionContext withProgress(List<LearningGoalProgress> progressTargets) {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        return new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                base.recommendationResult(), base.knowledgeGapReport(), base.difficultyProfile(),
                ReflectionTestFixtures.learningPathResult(1L, base.learningPathResult().learningGoals(),
                        progressTargets),
                base.tutorSessions(), base.interactions(), base.feedbackEntries(), base.adaptations(),
                base.studentProfile());
    }

    @Test
    void highProgressRatioYieldsHighEffectiveness() {
        ReflectionContext context = withProgress(List.of(
                new LearningGoalProgress("goal-1", 100.0, 95.0, LearningGoalStatus.ON_TRACK)));

        LearningPathEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.averageProgressRatio()).isGreaterThan(0.9);
        assertThat(result.pathEffectiveness().band()).isEqualTo(ReflectionScore.Band.HIGH);
    }

    @Test
    void lowProgressRatioYieldsLowEffectiveness() {
        ReflectionContext context = withProgress(List.of(
                new LearningGoalProgress("goal-1", 100.0, 5.0, LearningGoalStatus.AT_RISK)));

        LearningPathEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.averageProgressRatio()).isLessThan(0.2);
    }

    @Test
    void emptyProgressTargetsYieldsZeroRatio() {
        ReflectionContext context = withProgress(List.of());

        LearningPathEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.averageProgressRatio()).isZero();
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
