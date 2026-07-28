package com.smart.tutor.learningpath;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.recommendation.RecommendationResult;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
class LearningPathFactoryTest {
    private final LearningPathFactory factory = new LearningPathFactory();
    private LearningPathContext context() {
        return new LearningPathContext(1L, LearningAnalyticsScore.Band.MEDIUM, 60.0, 5.0, 70.0, 65.0, "STEADY",
                "MODERATE", 30, "ACHIEVEMENT", RecommendationResult.Priority.MEDIUM, List.of(), List.of(),
                KnowledgeGapScore.Band.MEDIUM, 50.0, List.of(), List.of(), DifficultyLevel.MODERATE, 55.0, List.of(),
                List.of(), 3.5, 4.0, 5, List.of());
    }
    private GoalRecommendation recommendation() {
        LearningGoal goal = LearningGoal.of("goal-1", 1L, LearningGoalType.SHORT_TERM, "Close Gaps", "description",
                List.of("Loops"), LearningGoalPriority.HIGH, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("headline",
                List.of()));
        LearningMilestone milestone = LearningMilestone.of("milestone-1", "goal-1", "Close first gap",
                List.of("Loops"), LocalDate.now().plusDays(3), LearningGoalStatus.NOT_STARTED);
        return GoalRecommendation.of(List.of(goal), roadmap, List.of(milestone), List.of(), List.of("goal-1"),
                LocalDate.now().plusDays(7), "explanation text");
    }
    @Test
    void buildAssemblesResultFromContextAndRecommendation() {
        LearningPathResult result = factory.build(1L, context(), recommendation());
        assertThat(result.learningPathId()).startsWith("learning-path-1-");
        assertThat(result.studentId()).isEqualTo(1L);
        assertThat(result.learningGoals()).hasSize(1);
        assertThat(result.priorityOrder()).containsExactly("goal-1");
    }
    @Test
    void buildDerivesSummaryHeadlineAndHighlights() {
        LearningPathResult result = factory.build(1L, context(), recommendation());
        assertThat(result.learningSummary().headline()).contains("1 goals").contains("1 milestones");
        assertThat(result.learningSummary().highlights()).anyMatch(highlight -> highlight.contains("Close Gaps"));
        assertThat(result.learningSummary().highlights()).contains("explanation text");
    }
    @Test
    void buildRejectsNullArguments() {
        LearningPathContext context = context();
        GoalRecommendation recommendation = recommendation();
        assertThatThrownBy(() -> factory.build(null, context, recommendation))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, null, recommendation)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> factory.build(1L, context, null)).isInstanceOf(NullPointerException.class);
    }
}
