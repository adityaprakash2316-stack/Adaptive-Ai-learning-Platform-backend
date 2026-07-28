package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LearningGoalPlannerTest {

    private final LearningGoalPlanner planner = new LearningGoalPlanner();

    private LearningPathContext context(KnowledgeGapScore.Band gapBand, RecommendationResult.Priority priority,
                                         DifficultyLevel difficultyLevel, LearningAnalyticsScore.Band masteryBand) {
        return new LearningPathContext(1L, masteryBand, 60.0, 5.0, 70.0, 65.0, "STEADY", "MODERATE", 30,
                "ACHIEVEMENT", priority, List.of("Loops", "Recursion"), List.of("Arrays"), gapBand, 50.0,
                List.of("Recursion"), List.of("Pointers"), difficultyLevel, 55.0, List.of("Loops"),
                List.of("Recursion", "Pointers"), 3.5, 4.0, 5, List.of("STABLE"));
    }

    @Test
    void planReturnsFourGoalsCoveringAllTimeHorizons() {
        LearningPathContext context = context(KnowledgeGapScore.Band.MEDIUM, RecommendationResult.Priority.MEDIUM,
                DifficultyLevel.MODERATE, LearningAnalyticsScore.Band.MEDIUM);

        List<LearningGoal> goals = planner.plan(context);

        assertThat(goals).hasSize(4);
        assertThat(goals).extracting(LearningGoal::type).containsExactly(LearningGoalType.SHORT_TERM,
                LearningGoalType.WEEKLY, LearningGoalType.MONTHLY, LearningGoalType.LONG_TERM);
    }

    @Test
    void shortTermGoalPriorityEscalatesWithHighGapSeverity() {
        LearningPathContext context = context(KnowledgeGapScore.Band.HIGH, RecommendationResult.Priority.LOW,
                DifficultyLevel.EASY, LearningAnalyticsScore.Band.LOW);

        List<LearningGoal> goals = planner.plan(context);

        assertThat(goals.get(0).priority()).isEqualTo(LearningGoalPriority.CRITICAL);
    }

    @Test
    void monthlyGoalPriorityIsHighForChallengingDifficulty() {
        LearningPathContext context = context(KnowledgeGapScore.Band.LOW, RecommendationResult.Priority.LOW,
                DifficultyLevel.CHALLENGING, LearningAnalyticsScore.Band.MEDIUM);

        List<LearningGoal> goals = planner.plan(context);

        assertThat(goals.get(2).priority()).isEqualTo(LearningGoalPriority.HIGH);
    }

    @Test
    void goalsAllStartInNotStartedStatus() {
        LearningPathContext context = context(KnowledgeGapScore.Band.MEDIUM, RecommendationResult.Priority.MEDIUM,
                DifficultyLevel.MODERATE, LearningAnalyticsScore.Band.MEDIUM);

        List<LearningGoal> goals = planner.plan(context);

        assertThat(goals).allMatch(goal -> goal.status() == LearningGoalStatus.NOT_STARTED);
    }

    @Test
    void planRejectsNullContext() {
        assertThatThrownBy(() -> planner.plan(null)).isInstanceOf(NullPointerException.class);
    }
}
