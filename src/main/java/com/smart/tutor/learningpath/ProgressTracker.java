package com.smart.tutor.learningpath;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class ProgressTracker {

    private static final double AT_RISK_THRESHOLD = 30.0;
    private static final int AT_RISK_DAYS_REMAINING = 3;

    public List<LearningGoalProgress> track(List<LearningGoal> goals, LearningPathContext context) {
        Objects.requireNonNull(goals, "goals");
        Objects.requireNonNull(context, "context");

        List<LearningGoalProgress> progressTargets = new ArrayList<>();
        for (LearningGoal goal : goals) {
            progressTargets.add(trackGoal(goal, context));
        }
        return List.copyOf(progressTargets);
    }

    private LearningGoalProgress trackGoal(LearningGoal goal, LearningPathContext context) {
        long total = goal.targetConcepts().size();
        long mastered = goal.targetConcepts().stream()
                .filter(concept -> context.strongConcepts().contains(concept))
                .count();

        double currentPercentComplete = total == 0 ? 100.0 : (mastered * 100.0) / total;
        double targetPercentComplete = 100.0;

        LearningGoalStatus status;
        if (currentPercentComplete >= targetPercentComplete) {
            status = LearningGoalStatus.COMPLETED;
        } else if (isAtRisk(goal, currentPercentComplete)) {
            status = LearningGoalStatus.AT_RISK;
        } else if (currentPercentComplete > 0.0) {
            status = LearningGoalStatus.IN_PROGRESS;
        } else {
            status = LearningGoalStatus.NOT_STARTED;
        }

        return LearningGoalProgress.of(goal.goalId(), targetPercentComplete, currentPercentComplete, status);
    }

    private boolean isAtRisk(LearningGoal goal, double currentPercentComplete) {
        long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), goal.targetDate());
        return daysRemaining <= AT_RISK_DAYS_REMAINING && currentPercentComplete < AT_RISK_THRESHOLD;
    }
}
