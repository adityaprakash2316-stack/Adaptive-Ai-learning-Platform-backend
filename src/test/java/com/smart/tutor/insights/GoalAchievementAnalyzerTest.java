package com.smart.tutor.insights;

import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalPriority;
import com.smart.tutor.learningpath.LearningGoalStatus;
import com.smart.tutor.learningpath.LearningGoalType;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.learningpath.LearningPathSummary;
import com.smart.tutor.learningpath.LearningRoadmap;
import com.smart.tutor.learningpath.RoadmapSummary;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GoalAchievementAnalyzerTest {

    private final GoalAchievementAnalyzer analyzer = new GoalAchievementAnalyzer();

    @Test
    void classifiesGoalsByStatus() {
        LearningPathResult pathResult = LearningPathResult.of("path-1", 1L,
                List.of(
                        goal("g1", LearningGoalStatus.COMPLETED),
                        goal("g2", LearningGoalStatus.ON_TRACK),
                        goal("g3", LearningGoalStatus.AT_RISK)),
                LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("On track", List.of())),
                List.of(), List.of(), List.of(), LocalDate.now().plusDays(30),
                LearningPathSummary.of("Summary", List.of()));

        InsightsContext context = new InsightsContext(1L, InsightsTestFixtures.analyticsReport(), pathResult,
                InsightsTestFixtures.recommendationResult(), InsightsTestFixtures.personalizationProfile(),
                List.of(), Map.of(), Map.of(), List.of());

        GoalAchievementInsight result = analyzer.analyze(context);

        assertThat(result.totalGoals()).isEqualTo(3);
        assertThat(result.completedGoals()).isEqualTo(1);
        assertThat(result.onTrackGoals()).isEqualTo(1);
        assertThat(result.atRiskGoals()).isEqualTo(1);
        assertThat(result.atRiskGoalTitles()).containsExactly("Goal g3");
    }

    private static LearningGoal goal(String id, LearningGoalStatus status) {
        return LearningGoal.of(id, 1L, LearningGoalType.LONG_TERM, "Goal " + id, "desc", List.of(),
                LearningGoalPriority.MEDIUM, status, LocalDate.now().plusDays(30));
    }
}
