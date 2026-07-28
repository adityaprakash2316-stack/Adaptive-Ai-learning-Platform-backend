package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LearningPathMetricsServiceTest {

    @Test
    void snapshotReflectsGoalCountsAndPriorityDistribution() {
        LearningPathMetrics metrics = new LearningPathMetrics();
        LearningPathMetricsService service = new LearningPathMetricsService(metrics);

        LearningGoal criticalGoal = LearningGoal.of("goal-1", 1L, LearningGoalType.SHORT_TERM, "Goal", "description",
                List.of("Loops"), LearningGoalPriority.CRITICAL, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));
        LearningGoal highGoal = LearningGoal.of("goal-2", 1L, LearningGoalType.WEEKLY, "Goal", "description",
                List.of("Arrays"), LearningGoalPriority.HIGH, LearningGoalStatus.NOT_STARTED,
                LocalDate.now().plusDays(7));
        RoadmapSummary roadmapSummary = RoadmapSummary.of("headline", List.of());
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-1", 1L, List.of(), roadmapSummary);
        GoalRecommendation recommendation = GoalRecommendation.of(List.of(criticalGoal, highGoal), roadmap,
                List.of(), List.of(), List.of(), LocalDate.now().plusDays(7), "explanation");

        metrics.recordGenerated(recommendation);

        LearningPathMetrics.Snapshot snapshot = service.snapshot();

        assertThat(snapshot.totalPathsGenerated()).isEqualTo(1);
        assertThat(snapshot.averageGoalCount()).isEqualTo(2.0);
        assertThat(snapshot.totalCriticalPriorityGoals()).isEqualTo(1);
        assertThat(snapshot.totalHighPriorityGoals()).isEqualTo(1);
    }

    @Test
    void snapshotIsZeroedWhenNothingRecorded() {
        LearningPathMetrics metrics = new LearningPathMetrics();
        LearningPathMetricsService service = new LearningPathMetricsService(metrics);

        LearningPathMetrics.Snapshot snapshot = service.snapshot();

        assertThat(snapshot.totalPathsGenerated()).isZero();
        assertThat(snapshot.averageGoalCount()).isZero();
        assertThat(snapshot.averageMilestoneCount()).isZero();
    }
}
