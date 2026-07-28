package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LearningPathIntegrationTest {

    private GoalLearningPathEngine engine;
    private LearningPathFactory factory;

    @BeforeEach
    void setUp() {
        LearningGoalPlanner goalPlanner = new LearningGoalPlanner();
        MilestonePlanner milestonePlanner = new MilestonePlanner();
        ProgressTracker progressTracker = new ProgressTracker();
        LearningPathValidator validator = new LearningPathValidator();

        GoalLearningPathAnalyzer analyzer = new GoalLearningPathAnalyzer(goalPlanner, milestonePlanner,
                progressTracker, validator);
        GoalLearningPathManager manager = new GoalLearningPathManager(analyzer);
        engine = new GoalLearningPathEngine(manager);
        factory = new LearningPathFactory();
    }

    private LearningPathContext context() {
        return new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0, 65.0, "STEADY",
                "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.HIGH, List.of("Graphs", "Trees"),
                List.of("Loops"), KnowledgeGapScore.Band.HIGH, 70.0, List.of("Recursion"), List.of("Pointers"),
                DifficultyLevel.CHALLENGING, 65.0, List.of("Loops", "Arrays"), List.of("Recursion", "Pointers"),
                3.5, 4.0, 5, List.of("STABLE"));
    }

    @Test
    void fullPipelineProducesLearningPathResultWithFourGoalsAndOrderedMilestones() {
        LearningPathContext context = context();

        GoalRecommendation recommendation = engine.plan(context);
        LearningPathResult result = factory.build(1L, context, recommendation);

        assertThat(result.learningPathId()).startsWith("learning-path-1-");
        assertThat(result.studentId()).isEqualTo(1L);
        assertThat(result.learningGoals()).hasSize(4);
        assertThat(result.milestones()).isNotEmpty();
        assertThat(result.priorityOrder()).hasSize(4);
        assertThat(result.learningRoadmap().stages()).hasSize(4);
        assertThat(result.learningSummary().headline()).contains("4 goals");
    }

    @Test
    void fullPipelinePrioritizesCriticalGoalsFirst() {
        LearningPathContext context = context();

        GoalRecommendation recommendation = engine.plan(context);

        String topPriorityGoalId = recommendation.priorityOrder().get(0);
        LearningGoal topGoal = recommendation.goals().stream()
                .filter(goal -> goal.goalId().equals(topPriorityGoalId))
                .findFirst()
                .orElseThrow();

        assertThat(topGoal.priority()).isEqualTo(LearningGoalPriority.CRITICAL);
    }

    @Test
    void fullPipelineProducesValidatedStepOrderingInEveryPath() {
        LearningPathContext context = context();

        GoalRecommendation recommendation = engine.plan(context);

        recommendation.roadmap().stages().forEach(stage -> stage.paths().forEach(path -> {
            List<Integer> orders = path.steps().stream().map(LearningPathStep::stepOrder).toList();
            for (int i = 0; i < orders.size(); i++) {
                assertThat(orders.get(i)).isEqualTo(i + 1);
            }
        }));
    }
}
