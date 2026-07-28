package com.smart.tutor.educationalintelligence;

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
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.knowledgegap.KnowledgeGapConfidence;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.knowledgegap.KnowledgeGapSummary;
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
import com.smart.tutor.reflection.ReflectionConfidence;
import com.smart.tutor.reflection.ReflectionReport;
import com.smart.tutor.reflection.ReflectionScore;
import com.smart.tutor.reflection.ReflectionSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class EducationalIntelligenceTestFixtures {

    private EducationalIntelligenceTestFixtures() {
    }

    public static LearningAnalyticsReport analyticsReport(Long studentId, double velocity) {
        LearningStatistics stat = new LearningStatistics("mastery", 0.6, LearningAnalyticsScore.Band.MEDIUM,
                LearningAnalyticsTrend.Direction.STABLE, 10);
        return LearningAnalyticsReport.of("analytics-" + studentId, studentId,
                LearningAnalyticsSummary.of("Analytics summary", List.of("highlight")), stat, stat, stat,
                LearningAnalyticsScore.of(velocity), List.of(), List.of(), Map.of());
    }

    public static PersonalizationProfile personalizationProfile(Long studentId, double confidence) {
        return PersonalizationProfile.of("personalization-" + studentId, studentId, "VISUAL", "MODERATE", 30,
                "MODERATE", "DETAILED", "PROJECT", "WEEKLY", "MIXED", "CONVERSATIONAL", "INTRINSIC",
                PersonalizationConfidence.of(confidence), List.of(), List.of(),
                PersonalizationSummary.of("Personalization summary", List.of("highlight")));
    }

    public static KnowledgeGapReport knowledgeGapReport(Long studentId, double severity, double confidence) {
        return KnowledgeGapReport.of("gap-" + studentId, studentId, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), KnowledgeGapScore.of(severity), KnowledgeGapConfidence.of(confidence),
                List.of(), KnowledgeGapSummary.of("Gap summary", List.of("highlight")));
    }

    public static RecommendationResult recommendationResult(Long studentId, double score, double confidence) {
        return RecommendationResult.of("recommendation-" + studentId, studentId, List.of(), List.of(), List.of(),
                List.of(), RecommendationResult.Priority.MEDIUM, RecommendationScore.of(score),
                RecommendationConfidence.of(confidence), List.of(),
                RecommendationSummary.of("Recommendation summary", List.of("highlight")));
    }

    public static DifficultyProfile difficultyProfile(Long studentId, double challenge, double confidence) {
        return DifficultyProfile.of("difficulty-" + studentId, studentId, DifficultyLevel.MODERATE,
                DifficultyScore.of(challenge), DifficultyConfidence.of(confidence), "explanation", List.of(),
                DifficultySummary.of("Difficulty summary", List.of("highlight")));
    }

    public static LearningPathResult learningPathResult(Long studentId) {
        LearningRoadmap roadmap = LearningRoadmap.of("roadmap-" + studentId, studentId, List.of(),
                RoadmapSummary.of("Roadmap summary", List.of("highlight")));
        return LearningPathResult.of("learningpath-" + studentId, studentId, List.of(), roadmap, List.of(),
                List.of(), List.of(), LocalDate.now().plusDays(30),
                LearningPathSummary.of("Learning path summary", List.of("highlight")));
    }

    public static ReflectionReport reflectionReport(Long studentId, double reflectionScore, double confidence) {
        ReflectionScore score = ReflectionScore.of(reflectionScore);
        return ReflectionReport.of("reflection-" + studentId, studentId, score, score, score, score, score, score,
                score, List.of(), List.of(), List.of(), ReflectionConfidence.of(confidence), List.of(),
                ReflectionSummary.of("Reflection summary", List.of("highlight")));
    }

    public static EducationalIntelligenceContext context(Long studentId) {
        return context(studentId, 0.6, 0.4, 0.6, 0.6);
    }

    public static EducationalIntelligenceContext context(Long studentId, double velocity, double gapSeverity,
                                                           double recommendationScore, double reflectionScore) {
        return EducationalIntelligenceContext.from(studentId,
                analyticsReport(studentId, velocity),
                personalizationProfile(studentId, 0.6),
                knowledgeGapReport(studentId, gapSeverity, 0.6),
                recommendationResult(studentId, recommendationScore, 0.6),
                difficultyProfile(studentId, 0.6, 0.6),
                learningPathResult(studentId),
                reflectionReport(studentId, reflectionScore, 0.6));
    }

    public static EducationalIntelligenceContext mismatchedContext(Long studentId, Long wrongStudentId) {
        return EducationalIntelligenceContext.from(studentId,
                analyticsReport(studentId, 0.6),
                personalizationProfile(wrongStudentId, 0.6),
                knowledgeGapReport(studentId, 0.4, 0.6),
                recommendationResult(studentId, 0.6, 0.6),
                difficultyProfile(studentId, 0.6, 0.6),
                learningPathResult(studentId),
                reflectionReport(studentId, 0.6, 0.6));
    }
}
