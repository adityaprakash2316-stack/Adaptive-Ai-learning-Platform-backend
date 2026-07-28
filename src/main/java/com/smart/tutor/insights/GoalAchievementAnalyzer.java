package com.smart.tutor.insights;

import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * Goal Achievement Insights (Learning Insights Engine). See {@link GoalAchievementInsight}.
 */
@Component
public class GoalAchievementAnalyzer {

    public GoalAchievementInsight analyze(InsightsContext context) {
        Objects.requireNonNull(context, "context");
        List<LearningGoal> goals = context.learningPathResult().learningGoals();

        long total = goals.size();
        long completed = goals.stream().filter(g -> g.status() == LearningGoalStatus.COMPLETED).count();
        long onTrack = goals.stream().filter(g -> g.status() == LearningGoalStatus.ON_TRACK).count();
        long atRisk = goals.stream().filter(g -> g.status() == LearningGoalStatus.AT_RISK).count();

        double ratio = total == 0 ? 0.0 : (completed + (onTrack * 0.5) - (atRisk * 0.25)) / (double) total;

        List<String> atRiskTitles = goals.stream()
                .filter(g -> g.status() == LearningGoalStatus.AT_RISK)
                .map(LearningGoal::title)
                .toList();

        return new GoalAchievementInsight(total, completed, onTrack, atRisk, Math.max(0.0, ratio), atRiskTitles);
    }
}
