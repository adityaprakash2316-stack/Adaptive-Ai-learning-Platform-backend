package com.smart.tutor.insights;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsSummary;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalPriority;
import com.smart.tutor.learningpath.LearningGoalStatus;
import com.smart.tutor.learningpath.LearningGoalType;
import com.smart.tutor.learningpath.LearningPathResult;
import com.smart.tutor.learningpath.LearningPathSummary;
import com.smart.tutor.learningpath.LearningRoadmap;
import com.smart.tutor.learningpath.RoadmapSummary;
import com.smart.tutor.personalization.PersonalizationConfidence;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationSummary;
import com.smart.tutor.recommendation.RecommendationConfidence;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationScore;
import com.smart.tutor.recommendation.RecommendationSummary;

import java.time.LocalDate;
import java.util.List;

public final class InsightsTestFixtures {

    private InsightsTestFixtures() {
    }

    public static LearningAnalyticsReport analyticsReport() {
        return LearningAnalyticsReport.of("analytics-1", 1L,
                LearningAnalyticsSummary.of("Solid overall progress", List.of()),
                LearningStatistics.of("mastery", LearningAnalyticsScore.of(0.6), LearningAnalyticsTrend.of("mastery", List.of(0.5, 0.6)), 10),
                LearningStatistics.of("engagement", LearningAnalyticsScore.of(0.7), LearningAnalyticsTrend.of("engagement", List.of(0.6, 0.7)), 10),
                LearningStatistics.of("accuracy", LearningAnalyticsScore.of(0.65), LearningAnalyticsTrend.of("accuracy", List.of(0.6, 0.65)), 10),
                LearningAnalyticsScore.of(0.55),
                List.of(LearningAnalyticsTrend.of("mastery", List.of(0.5, 0.6))),
                List.of(), java.util.Map.of());
    }

    public static LearningPathResult learningPathResult() {
        return LearningPathResult.of("path-1", 1L,
                List.of(LearningGoal.of("goal-1", 1L, LearningGoalType.LONG_TERM, "Master fractions",
                        "Reach 90% mastery in fractions", List.of("fractions"), LearningGoalPriority.HIGH,
                        LearningGoalStatus.ON_TRACK, LocalDate.now().plusDays(30))),
                LearningRoadmap.of("roadmap-1", 1L, List.of(), RoadmapSummary.of("On track", List.of())),
                List.of(), List.of(), List.of(), LocalDate.now().plusDays(30),
                LearningPathSummary.of("Steady progress toward goals", List.of()));
    }

    public static RecommendationResult recommendationResult() {
        return RecommendationResult.of("rec-1", 1L, List.of(), List.of(), List.of(), List.of(),
                RecommendationResult.Priority.MEDIUM, RecommendationScore.of(0.6), RecommendationConfidence.of(0.6),
                List.of(), RecommendationSummary.of("Keep practicing weak topics", List.of()));
    }

    public static PersonalizationProfile personalizationProfile() {
        return PersonalizationProfile.of("profile-1", 1L, "visual", "moderate", 25, "medium", "step-by-step",
                "worked-examples", "weekly", "formative", "guided", "achievement-driven",
                PersonalizationConfidence.of(0.7), List.of(), List.of(),
                PersonalizationSummary.of("Visual learner, moderate pace", List.of()));
    }
}
