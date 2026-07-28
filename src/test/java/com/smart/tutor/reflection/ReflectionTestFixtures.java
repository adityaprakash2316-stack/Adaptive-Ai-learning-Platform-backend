package com.smart.tutor.reflection;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.analytics.LearningAnalyticsSummary;
import com.smart.tutor.analytics.LearningAnalyticsTrend;
import com.smart.tutor.analytics.LearningStatistics;
import com.smart.tutor.difficulty.DifficultyConfidence;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.difficulty.DifficultyScore;
import com.smart.tutor.difficulty.DifficultySummary;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.knowledgegap.KnowledgeGapSummary;
import com.smart.tutor.learningpath.LearningGoal;
import com.smart.tutor.learningpath.LearningGoalPriority;
import com.smart.tutor.learningpath.LearningGoalProgress;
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
import java.time.LocalDateTime;
import java.util.List;

public final class ReflectionTestFixtures {

    private ReflectionTestFixtures() {
    }

    public static LearningAnalyticsReport analyticsReport(Long studentId) {
        LearningStatistics stat = new LearningStatistics("mastery", 0.6, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsTrend.Direction.STABLE, 10);
        return LearningAnalyticsReport.of("analytics-" + studentId, studentId,
                LearningAnalyticsSummary.of("Analytics summary", List.of("highlight")), stat, stat, stat,
                LearningAnalyticsScore.of(0.6), List.of(), List.of(), java.util.Map.of());
    }

    public static PersonalizationProfile personalizationProfile(Long studentId) {
        return PersonalizationProfile.of("personalization-" + studentId, studentId, "VISUAL", "MODERATE", 30,
                "MODERATE", "DETAILED", "PROJECT", "WEEKLY", "MIXED", "CONVERSATIONAL", "INTRINSIC",
                PersonalizationConfidence.of(0.6), List.of(), List.of(),
                PersonalizationSummary.of("Personalization summary", List.of("highlight")));
    }

    public static RecommendationResult recommendationResult(Long studentId, double score, double confidence) {
        return RecommendationResult.of("recommendation-" + studentId, studentId, List.of(), List.of(), List.of(),
                List.of(), RecommendationResult.Priority.MEDIUM, RecommendationScore.of(score),
                RecommendationConfidence.of(confidence), List.of(),
                RecommendationSummary.of("Recommendation summary", List.of("highlight")));
    }

    public static KnowledgeGapReport knowledgeGapReport(Long studentId) {
        return KnowledgeGapReport.of("gap-" + studentId, studentId, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), KnowledgeGapScore.of(0.4), KnowledgeGapConfidence.of(0.6),
                List.of(), KnowledgeGapSummary.of("Gap summary", List.of("highlight")));
    }

    public static DifficultyProfile difficultyProfile(Long studentId, DifficultyLevel level, double challengeValue,
                                                        double confidenceValue) {
        return DifficultyProfile.of("difficulty-" + studentId, studentId, level, DifficultyScore.of(challengeValue),
                DifficultyConfidence.of(confidenceValue), "explanation", List.of(),
                DifficultySummary.of("Difficulty summary", List.of("highlight")));
    }

    public static LearningPathResult learningPathResult(Long studentId, List<LearningGoal> goals,
                                                          List<LearningGoalProgress> progressTargets) {
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-" + studentId, studentId, List.of(),
                RoadmapSummary.of("Roadmap summary", List.of("highlight")));
        return LearningPathResult.of("learningpath-" + studentId, studentId, goals, roadmap, List.of(),
                progressTargets, List.of(), LocalDate.now().plusDays(30),
                LearningPathSummary.of("Learning path summary", List.of("highlight")));
    }

    public static LearningGoal goal(Long studentId, LearningGoalStatus status) {
        return LearningGoal.of("goal-" + studentId + "-" + status, studentId, LearningGoalType.WEEKLY,
                "Goal title", "Goal description", List.of("concept"), LearningGoalPriority.MEDIUM, status,
                LocalDate.now().plusDays(7));
    }

    public static ReflectionContext.FeedbackSnapshot feedback(double performance, LocalDateTime createdAt) {
        return new ReflectionContext.FeedbackSnapshot("FEEDBACK", 0.6, performance, createdAt);
    }

    public static ReflectionContext.InteractionSnapshot interaction(double accuracy, double engagement,
                                                                      LocalDateTime createdAt) {
        return new ReflectionContext.InteractionSnapshot("QUIZ", "CORRECT", accuracy, 0.5, engagement, 0.5, 0.5, 1,
                1000L, createdAt);
    }

    public static ReflectionContext.TutorSessionSnapshot session(double completionPercentage,
                                                                   LocalDateTime createdAt) {
        return new ReflectionContext.TutorSessionSnapshot("session-1", "COMPLETED", completionPercentage,
                createdAt, createdAt.plusMinutes(30), createdAt);
    }

    public static ReflectionContext.StudentProfileSnapshot studentProfile(double masteryTrend,
                                                                            double confidenceTrend) {
        return new ReflectionContext.StudentProfileSnapshot(0.6, 0.6, 0.5, masteryTrend, confidenceTrend, 0.6, 0.2,
                0.5, 0.6, 0.6);
    }

    public static ReflectionContext context(Long studentId) {
        return new ReflectionContext(studentId, analyticsReport(studentId), personalizationProfile(studentId),
                recommendationResult(studentId, 0.6, 0.6), knowledgeGapReport(studentId),
                difficultyProfile(studentId, DifficultyLevel.MODERATE, 0.6, 0.6),
                learningPathResult(studentId, List.of(goal(studentId, LearningGoalStatus.ON_TRACK)),
                        List.of(new LearningGoalProgress("goal-1", 100.0, 60.0, LearningGoalStatus.ON_TRACK))),
                List.of(session(70.0, LocalDateTime.now().minusDays(5))),
                List.of(interaction(0.6, 0.5, LocalDateTime.now().minusDays(4)),
                        interaction(0.7, 0.6, LocalDateTime.now().minusDays(1))),
                List.of(feedback(0.6, LocalDateTime.now().minusDays(4)),
                        feedback(0.7, LocalDateTime.now().minusDays(1))),
                List.of(),
                studentProfile(0.1, 0.1));
    }
}
