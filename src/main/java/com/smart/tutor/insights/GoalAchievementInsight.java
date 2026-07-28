package com.smart.tutor.insights;

import java.util.List;
import java.util.Objects;

/**
 * Goal Achievement Insights (Learning Insights Engine).
 *
 * <p>Summarizes {@code GoalLearningPathService}'s current {@code LearningGoal}/{@code
 * LearningGoalProgress} data for a student -- how many goals are completed/on-track/at-risk, and
 * an overall achievement ratio. Deliberately independent of {@code
 * reflection.GoalAchievementEvaluator} (which needs a fully-assembled {@code ReflectionContext}
 * across six other engines): this reads the same {@code LearningGoal} list directly from the
 * goal/path result already fetched for the report, so the Insights Engine doesn't have to stand
 * up the whole Reflection pipeline just to report on goals.
 */
public record GoalAchievementInsight(long totalGoals, long completedGoals, long onTrackGoals, long atRiskGoals,
                                      double achievementRatio, List<String> atRiskGoalTitles) {

    public GoalAchievementInsight {
        atRiskGoalTitles = atRiskGoalTitles == null ? List.of() : List.copyOf(atRiskGoalTitles);
        achievementRatio = Math.max(0.0, Math.min(1.0, achievementRatio));
    }
}
