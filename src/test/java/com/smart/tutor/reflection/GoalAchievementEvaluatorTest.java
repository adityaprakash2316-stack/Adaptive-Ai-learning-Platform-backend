package com.smart.tutor.reflection;

import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GoalAchievementEvaluatorTest {

    private final GoalAchievementEvaluator evaluator = new GoalAchievementEvaluator();

    private ReflectionContext withGoals(List<LearningGoal> goals) {
        ReflectionContext base = ReflectionTestFixtures.context(1L);
        return new ReflectionContext(1L, base.analyticsReport(), base.personalizationProfile(),
                base.recommendationResult(), base.knowledgeGapReport(), base.difficultyProfile(),
                ReflectionTestFixtures.learningPathResult(1L, goals, base.learningPathResult().progressTargets()),
                base.tutorSessions(), base.interactions(), base.feedbackEntries(), base.adaptations(),
                base.studentProfile());
    }

    @Test
    void allGoalsCompletedYieldsMaximumAchievement() {
        ReflectionContext context = withGoals(List.of(
                ReflectionTestFixtures.goal(1L, LearningGoalStatus.COMPLETED),
                ReflectionTestFixtures.goal(1L, LearningGoalStatus.COMPLETED)));

        GoalAchievementEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.completedGoals()).isEqualTo(2);
        assertThat(result.totalGoals()).isEqualTo(2);
        assertThat(result.achievementScore().band()).isEqualTo(ReflectionScore.Band.HIGH);
    }

    @Test
    void atRiskGoalsReduceAchievementScore() {
        ReflectionContext context = withGoals(List.of(
                ReflectionTestFixtures.goal(1L, LearningGoalStatus.AT_RISK),
                ReflectionTestFixtures.goal(1L, LearningGoalStatus.AT_RISK)));

        GoalAchievementEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.completedGoals()).isZero();
        assertThat(result.achievementScore().value()).isLessThan(0.5);
    }

    @Test
    void noGoalsYieldsZeroAchievement() {
        ReflectionContext context = withGoals(List.of());

        GoalAchievementEvaluator.Result result = evaluator.evaluate(context);

        assertThat(result.totalGoals()).isZero();
        assertThat(result.achievementScore().value()).isZero();
    }

    @Test
    void evaluateRejectsNullContext() {
        assertThatThrownBy(() -> evaluator.evaluate(null)).isInstanceOf(NullPointerException.class);
    }
}
