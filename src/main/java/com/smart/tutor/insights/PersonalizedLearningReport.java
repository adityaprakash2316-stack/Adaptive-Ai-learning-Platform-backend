package com.smart.tutor.insights;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record PersonalizedLearningReport(
        String insightId,
        Long studentId,
        StudentProgressInsight progress,
        List<TopicInsight> weakTopics,
        List<TopicInsight> strongTopics,
        List<TopicInsight> conceptMastery,
        LearningTrendInsight trends,
        List<TimeWindowPerformance> timeBasedPerformance,
        GoalAchievementInsight goalAchievement,
        List<SkillGrowthInsight> skillGrowth,
        String personalizationSummary,
        List<String> recommendedNextTopics,
        List<ActionableInsight> actionableInsights,
        LocalDateTime generatedAt) {

    public PersonalizedLearningReport {
        Objects.requireNonNull(insightId, "insightId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(progress, "progress");
        weakTopics = weakTopics == null ? List.of() : List.copyOf(weakTopics);
        strongTopics = strongTopics == null ? List.of() : List.copyOf(strongTopics);
        conceptMastery = conceptMastery == null ? List.of() : List.copyOf(conceptMastery);
        Objects.requireNonNull(trends, "trends");
        timeBasedPerformance = timeBasedPerformance == null ? List.of() : List.copyOf(timeBasedPerformance);
        Objects.requireNonNull(goalAchievement, "goalAchievement");
        skillGrowth = skillGrowth == null ? List.of() : List.copyOf(skillGrowth);
        recommendedNextTopics = recommendedNextTopics == null ? List.of() : List.copyOf(recommendedNextTopics);
        actionableInsights = actionableInsights == null ? List.of() : List.copyOf(actionableInsights);
        Objects.requireNonNull(generatedAt, "generatedAt");
    }
}
