package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class LearningPathMetricsTest {

    private final LearningPathMetrics metrics = new LearningPathMetrics();

    private LearningGoal goal(String id, LearningGoalPriority priority) {
        return LearningGoal.of(id, 1L, LearningGoalType.SHORT_TERM, "title", "description", List.of("Loops"),
                priority, LearningGoalStatus.NOT_STARTED, LocalDate.now().plusDays(7));
    }

    private LearningRoadmap roadmap(String id) {
        return LearningRoadmap.of(id, 1L, List.of(), RoadmapSummary.of("headline", List.of()));
    }

    @Test
    void snapshotStartsAtZero() {
        LearningPathMetrics.Snapshot snapshot = metrics.snapshot();

        assertThat(snapshot.totalPathsGenerated()).isZero();
        assertThat(snapshot.averageGoalCount()).isZero();
        assertThat(snapshot.averageMilestoneCount()).isZero();
        assertThat(snapshot.totalLowPriorityGoals()).isZero();
        assertThat(snapshot.totalMediumPriorityGoals()).isZero();
        assertThat(snapshot.totalHighPriorityGoals()).isZero();
        assertThat(snapshot.totalCriticalPriorityGoals()).isZero();
    }

    @Test
    void recordGeneratedIncrementsTotalsAndPriorityCounts() {
        GoalRecommendation recommendation = GoalRecommendation.of(
                List.of(goal("goal-1", LearningGoalPriority.HIGH), goal("goal-2", LearningGoalPriority.CRITICAL)),
                roadmap("roadmap-1"),
                List.of(LearningMilestone.of("milestone-1", "goal-1", "Milestone", List.of("Loops"),
                        LocalDate.now().plusDays(7), LearningGoalStatus.NOT_STARTED)),
                List.of(), List.of("goal-1", "goal-2"), LocalDate.now().plusDays(7), "explanation");

        metrics.recordGenerated(recommendation);

        LearningPathMetrics.Snapshot snapshot = metrics.snapshot();
        assertThat(snapshot.totalPathsGenerated()).isEqualTo(1);
        assertThat(snapshot.averageGoalCount()).isCloseTo(2.0, within(0.001));
        assertThat(snapshot.averageMilestoneCount()).isCloseTo(1.0, within(0.001));
        assertThat(snapshot.totalHighPriorityGoals()).isEqualTo(1);
        assertThat(snapshot.totalCriticalPriorityGoals()).isEqualTo(1);
        assertThat(snapshot.totalLowPriorityGoals()).isZero();
        assertThat(snapshot.totalMediumPriorityGoals()).isZero();
    }

    @Test
    void recordGeneratedAveragesAcrossMultipleCalls() {
        GoalRecommendation first = GoalRecommendation.of(List.of(goal("goal-1", LearningGoalPriority.LOW)),
                roadmap("roadmap-1"), List.of(), List.of(), List.of("goal-1"), LocalDate.now().plusDays(7),
                "explanation");
        GoalRecommendation second = GoalRecommendation.of(
                List.of(goal("goal-2", LearningGoalPriority.MEDIUM), goal("goal-3", LearningGoalPriority.MEDIUM)),
                roadmap("roadmap-2"), List.of(), List.of(), List.of("goal-2", "goal-3"), LocalDate.now().plusDays(7),
                "explanation");

        metrics.recordGenerated(first);
        metrics.recordGenerated(second);

        LearningPathMetrics.Snapshot snapshot = metrics.snapshot();
        assertThat(snapshot.totalPathsGenerated()).isEqualTo(2);
        assertThat(snapshot.averageGoalCount()).isCloseTo(1.5, within(0.001));
        assertThat(snapshot.totalLowPriorityGoals()).isEqualTo(1);
        assertThat(snapshot.totalMediumPriorityGoals()).isEqualTo(2);
    }
}
