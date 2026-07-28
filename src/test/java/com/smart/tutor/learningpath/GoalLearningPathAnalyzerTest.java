package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalLearningPathAnalyzerTest {

    @Mock
    private LearningGoalPlanner goalPlanner;

    @Mock
    private MilestonePlanner milestonePlanner;

    @Mock
    private ProgressTracker progressTracker;

    @Mock
    private LearningPathValidator validator;

    private GoalLearningPathAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new GoalLearningPathAnalyzer(goalPlanner, milestonePlanner, progressTracker, validator);
    }

    private LearningPathContext context() {
        return new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0, 65.0, "STEADY",
                "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(), List.of(),
                KnowledgeGapScore.Band.MEDIUM, 50.0, List.of(), List.of(), DifficultyLevel.MODERATE, 55.0,
                List.of("Loops"), List.of(), 3.5, 4.0, 5, List.of());
    }

    private LearningGoal goal(String id, LearningGoalType type, LearningGoalPriority priority, LocalDate targetDate) {
        return LearningGoal.of(id, 1L, type, id + "-title", "description", List.of("Loops"), priority,
                LearningGoalStatus.NOT_STARTED, targetDate);
    }

    @Test
    void analyzeAssemblesRecommendationFromCollaborators() {
        LearningGoal shortTermGoal = goal("goal-short", LearningGoalType.SHORT_TERM, LearningGoalPriority.CRITICAL,
                LocalDate.now().plusDays(7));
        LearningGoal weeklyGoal = goal("goal-weekly", LearningGoalType.WEEKLY, LearningGoalPriority.MEDIUM,
                LocalDate.now().plusDays(14));
        List<LearningGoal> goals = List.of(shortTermGoal, weeklyGoal);

        when(goalPlanner.plan(any(LearningPathContext.class))).thenReturn(goals);
        when(milestonePlanner.plan(shortTermGoal)).thenReturn(List.of(LearningMilestone.of("milestone-1",
                "goal-short", "Milestone", List.of("Loops"), LocalDate.now().plusDays(7),
                LearningGoalStatus.NOT_STARTED)));
        when(milestonePlanner.plan(weeklyGoal)).thenReturn(List.of());
        when(validator.validateAll(anyPathsList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(progressTracker.track(anyGoalsList(), any(LearningPathContext.class))).thenReturn(List.of(
                LearningGoalProgress.of("goal-short", 100.0, 50.0, LearningGoalStatus.IN_PROGRESS)));

        GoalRecommendation recommendation = analyzer.analyze(context());

        assertThat(recommendation.goals()).containsExactly(shortTermGoal, weeklyGoal);
        assertThat(recommendation.milestones()).hasSize(1);
        assertThat(recommendation.progressTargets()).hasSize(1);
        assertThat(recommendation.priorityOrder()).containsExactly("goal-short", "goal-weekly");
        assertThat(recommendation.expectedCompletionDate()).isEqualTo(LocalDate.now().plusDays(14));
        assertThat(recommendation.explanation()).contains("student 1");
        assertThat(recommendation.roadmap().stages()).hasSize(2);
    }

    @SuppressWarnings("unchecked")
    private List<LearningPath> anyPathsList() {
        return org.mockito.ArgumentMatchers.anyList();
    }

    @SuppressWarnings("unchecked")
    private List<LearningGoal> anyGoalsList() {
        return org.mockito.ArgumentMatchers.anyList();
    }

    @Test
    void analyzeRejectsNullContext() {
        assertThatThrownBy(() -> analyzer.analyze(null)).isInstanceOf(NullPointerException.class);
    }
}
