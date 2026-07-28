package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

@Component
public class LearningPathMetrics {

    private final LongAdder totalPathsGenerated = new LongAdder();
    private final DoubleAdder goalCountSum = new DoubleAdder();
    private final DoubleAdder milestoneCountSum = new DoubleAdder();
    private final LongAdder totalLowPriorityGoals = new LongAdder();
    private final LongAdder totalMediumPriorityGoals = new LongAdder();
    private final LongAdder totalHighPriorityGoals = new LongAdder();
    private final LongAdder totalCriticalPriorityGoals = new LongAdder();

    public void recordGenerated(GoalRecommendation recommendation) {
        totalPathsGenerated.increment();
        goalCountSum.add(recommendation.goals().size());
        milestoneCountSum.add(recommendation.milestones().size());
        recommendation.goals().forEach(goal -> {
            switch (goal.priority()) {
                case LOW -> totalLowPriorityGoals.increment();
                case MEDIUM -> totalMediumPriorityGoals.increment();
                case HIGH -> totalHighPriorityGoals.increment();
                case CRITICAL -> totalCriticalPriorityGoals.increment();
            }
        });
    }

    public Snapshot snapshot() {
        long total = totalPathsGenerated.sum();
        return new Snapshot(
                total,
                total == 0 ? 0.0 : goalCountSum.sum() / total,
                total == 0 ? 0.0 : milestoneCountSum.sum() / total,
                totalLowPriorityGoals.sum(),
                totalMediumPriorityGoals.sum(),
                totalHighPriorityGoals.sum(),
                totalCriticalPriorityGoals.sum());
    }

    public record Snapshot(long totalPathsGenerated, double averageGoalCount, double averageMilestoneCount,
                            long totalLowPriorityGoals, long totalMediumPriorityGoals, long totalHighPriorityGoals,
                            long totalCriticalPriorityGoals) {
    }
}
