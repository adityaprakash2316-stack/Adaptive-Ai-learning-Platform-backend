package com.smart.tutor.reflection;

import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class GoalAchievementEvaluator {

    public Result evaluate(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        List<LearningGoal> goals = context.learningPathResult().learningGoals();
        long totalGoals = goals.size();
        long completedGoals = goals.stream()
                .filter(goal -> goal.status() == LearningGoalStatus.COMPLETED)
                .count();
        long onTrackGoals = goals.stream()
                .filter(goal -> goal.status() == LearningGoalStatus.ON_TRACK)
                .count();
        long atRiskGoals = goals.stream()
                .filter(goal -> goal.status() == LearningGoalStatus.AT_RISK)
                .count();

        double achievementRatio = totalGoals == 0 ? 0.0
                : (completedGoals + (onTrackGoals * 0.5) - (atRiskGoals * 0.25)) / (double) totalGoals;

        String notes = completedGoals + " of " + totalGoals + " goal(s) completed, " + onTrackGoals
                + " on track, " + atRiskGoals + " at risk.";

        return new Result(ReflectionScore.of(achievementRatio), completedGoals, totalGoals, notes);
    }

    public record Result(ReflectionScore achievementScore, long completedGoals, long totalGoals, String notes) {
        public Result {
            Objects.requireNonNull(achievementScore, "achievementScore");
            Objects.requireNonNull(notes, "notes");
        }
    }
}
