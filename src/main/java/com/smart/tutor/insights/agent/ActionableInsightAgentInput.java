package com.smart.tutor.insights.agent;

import com.smart.tutor.insights.GoalAchievementInsight;
import com.smart.tutor.insights.TopicInsight;

import java.util.List;
import java.util.Objects;

public record ActionableInsightAgentInput(Long studentId, double masteryScore, double engagementScore,
                                           double accuracyScore, List<TopicInsight> weakTopics,
                                           List<TopicInsight> strongTopics, GoalAchievementInsight goals) {

    public ActionableInsightAgentInput {
        Objects.requireNonNull(studentId, "studentId");
        weakTopics = weakTopics == null ? List.of() : List.copyOf(weakTopics);
        strongTopics = strongTopics == null ? List.of() : List.copyOf(strongTopics);
        Objects.requireNonNull(goals, "goals");
    }
}
