package com.smart.tutor.insights.dto;

import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.insights.ActionableInsight;
import com.smart.tutor.insights.GoalAchievementInsight;
import com.smart.tutor.insights.SkillGrowthInsight;
import com.smart.tutor.insights.TimeWindowPerformance;
import com.smart.tutor.insights.TopicInsight;

import java.time.LocalDateTime;
import java.util.List;

public record PersonalizedLearningReportResponse(
        String insightId,
        Long studentId,
        String headline,
        double masteryScore,
        double engagementScore,
        double accuracyScore,
        double learningVelocity,
        List<TopicInsight> weakTopics,
        List<TopicInsight> strongTopics,
        List<TopicInsight> conceptMastery,
        String trendNarrative,
        List<LearningAnalyticsTrend> trends,
        List<TimeWindowPerformance> timeBasedPerformance,
        GoalAchievementInsight goalAchievement,
        List<SkillGrowthInsight> skillGrowth,
        String personalizationSummary,
        List<String> recommendedNextTopics,
        List<ActionableInsight> actionableInsights,
        LocalDateTime generatedAt) {
}
