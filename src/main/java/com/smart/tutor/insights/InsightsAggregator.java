package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.recommendation.TopicRecommendationGenerator;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class InsightsAggregator {

    private final WeakTopicAnalyzer weakTopicAnalyzer;
    private final StrongTopicAnalyzer strongTopicAnalyzer;
    private final ConceptMasteryAnalyzer conceptMasteryAnalyzer;
    private final LearningTrendAnalyzer trendAnalyzer;
    private final TimeBasedPerformanceAnalyzer timeBasedPerformanceAnalyzer;
    private final GoalAchievementAnalyzer goalAchievementAnalyzer;
    private final SkillGrowthTracker skillGrowthTracker;
    private final ActionableInsightGenerator actionableInsightGenerator;

    public InsightsAggregator(WeakTopicAnalyzer weakTopicAnalyzer, StrongTopicAnalyzer strongTopicAnalyzer,
                               ConceptMasteryAnalyzer conceptMasteryAnalyzer, LearningTrendAnalyzer trendAnalyzer,
                               TimeBasedPerformanceAnalyzer timeBasedPerformanceAnalyzer,
                               GoalAchievementAnalyzer goalAchievementAnalyzer, SkillGrowthTracker skillGrowthTracker,
                               ActionableInsightGenerator actionableInsightGenerator) {
        this.weakTopicAnalyzer = weakTopicAnalyzer;
        this.strongTopicAnalyzer = strongTopicAnalyzer;
        this.conceptMasteryAnalyzer = conceptMasteryAnalyzer;
        this.trendAnalyzer = trendAnalyzer;
        this.timeBasedPerformanceAnalyzer = timeBasedPerformanceAnalyzer;
        this.goalAchievementAnalyzer = goalAchievementAnalyzer;
        this.skillGrowthTracker = skillGrowthTracker;
        this.actionableInsightGenerator = actionableInsightGenerator;
    }

    public PersonalizedLearningReport aggregate(InsightsContext context) {
        LearningAnalyticsReport analytics = context.analyticsReport();

        StudentProgressInsight progress = new StudentProgressInsight(
                context.studentId(), analytics.masteryStatistics(), analytics.engagementStatistics(),
                analytics.accuracyStatistics(), analytics.learningVelocity(), analytics.learningSummary().headline());

        List<TopicInsight> weak = weakTopicAnalyzer.analyze(context);
        List<TopicInsight> strong = strongTopicAnalyzer.analyze(context);
        List<TopicInsight> conceptMastery = conceptMasteryAnalyzer.analyze(context);
        LearningTrendInsight trends = trendAnalyzer.analyze(context);
        List<TimeWindowPerformance> timeWindows = timeBasedPerformanceAnalyzer.analyze(context);
        GoalAchievementInsight goals = goalAchievementAnalyzer.analyze(context);
        List<SkillGrowthInsight> skillGrowth = skillGrowthTracker.analyze(context);

        List<String> recommendedTopics = context.recommendationResult().recommendedTopics().stream()
                .map(TopicRecommendationGenerator.Item::topic)
                .toList();

        String personalizationSummary = context.personalizationProfile().profileSummary() != null
                ? context.personalizationProfile().profileSummary().headline()
                : context.personalizationProfile().learningStyle();

        List<ActionableInsight> actionable = actionableInsightGenerator.generate(context, weak, strong, goals);

        return new PersonalizedLearningReport(
                UUID.randomUUID().toString(), context.studentId(), progress, weak, strong, conceptMastery, trends,
                timeWindows, goals, skillGrowth, personalizationSummary, recommendedTopics, actionable,
                LocalDateTime.now());
    }
}
