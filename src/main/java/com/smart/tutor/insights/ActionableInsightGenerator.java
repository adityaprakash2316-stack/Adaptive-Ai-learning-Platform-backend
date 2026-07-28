package com.smart.tutor.insights;

import com.smart.tutor.insights.agent.ActionableInsightAgent;
import com.smart.tutor.insights.agent.ActionableInsightAgentInput;
import com.smart.tutor.insights.agent.ActionableInsightNarrative;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class ActionableInsightGenerator {

    private final ActionableInsightAgent agent;

    public ActionableInsightGenerator(ActionableInsightAgent agent) {
        this.agent = agent;
    }

    public List<ActionableInsight> generate(InsightsContext context, List<TopicInsight> weakTopics,
                                             List<TopicInsight> strongTopics, GoalAchievementInsight goals) {
        Objects.requireNonNull(context, "context");
        List<ActionableInsight> insights = new ArrayList<>();

        for (TopicInsight t : weakTopics) {
            insights.add(new ActionableInsight(ActionableInsight.Category.WEAK_TOPIC,
                    "Review " + t.conceptName(),
                    "Mastery is at " + Math.round(t.masteryScore() * 100) + "%. Targeted practice here has the highest payoff.",
                    t.masteryScore() < 0.3 ? ActionableInsight.Priority.HIGH : ActionableInsight.Priority.MEDIUM,
                    false));
        }

        if (!strongTopics.isEmpty()) {
            TopicInsight best = strongTopics.get(0);
            insights.add(new ActionableInsight(ActionableInsight.Category.STRONG_TOPIC,
                    "Build on " + best.conceptName(),
                    "Strongest concept at " + Math.round(best.masteryScore() * 100) + "% mastery -- a good base for the next topic in this subject.",
                    ActionableInsight.Priority.LOW, false));
        }

        if (goals.atRiskGoals() > 0) {
            insights.add(new ActionableInsight(ActionableInsight.Category.GOAL,
                    goals.atRiskGoals() + " goal(s) at risk",
                    "At-risk goals: " + String.join(", ", goals.atRiskGoalTitles()),
                    ActionableInsight.Priority.HIGH, false));
        }

        ActionableInsightAgentInput agentInput = new ActionableInsightAgentInput(
                context.studentId(),
                context.analyticsReport().masteryStatistics().value(),
                context.analyticsReport().engagementStatistics().value(),
                context.analyticsReport().accuracyStatistics().value(),
                weakTopics, strongTopics, goals);
        ActionableInsightNarrative narrative = agent.run(agentInput);

        if (narrative.getStudyPlan() != null && !narrative.getStudyPlan().isBlank()) {
            insights.add(new ActionableInsight(ActionableInsight.Category.STUDY_PLAN,
                    "Suggested study plan", narrative.getStudyPlan(), ActionableInsight.Priority.MEDIUM, true));
        }
        if (narrative.getPredictedOutcome() != null && !narrative.getPredictedOutcome().isBlank()) {
            insights.add(new ActionableInsight(ActionableInsight.Category.PREDICTION,
                    "Predicted outcome", narrative.getPredictedOutcome(), ActionableInsight.Priority.LOW, true));
        }

        return List.copyOf(insights);
    }
}
