package com.smart.tutor.intelligence;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.knowledgegap.KnowledgeGapMapper;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapService;
import com.smart.tutor.knowledgegap.dto.KnowledgeGapDTO;
import com.smart.tutor.model.Achievement;
import com.smart.tutor.model.Intervention;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.recommendation.PracticeRecommendationGenerator;
import com.smart.tutor.recommendation.RecommendationResult;
import com.smart.tutor.recommendation.RecommendationService;
import com.smart.tutor.recommendation.ResourceRecommendationGenerator;
import com.smart.tutor.recommendation.RevisionRecommendationGenerator;
import com.smart.tutor.recommendation.TopicRecommendationGenerator;
import com.smart.tutor.reflection.ReflectionMapper;
import com.smart.tutor.reflection.ReflectionReport;
import com.smart.tutor.reflection.SelfReflectionService;
import com.smart.tutor.achievement.AchievementService;
import com.smart.tutor.service.AnalyticsService;
import com.smart.tutor.success.StudentRiskProfile;
import com.smart.tutor.success.StudentSuccessService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class IntelligenceService {

    private final AnalyticsService analyticsService;
    private final PersonalizationService personalizationService;
    private final SelfReflectionService selfReflectionService;
    private final ReflectionMapper reflectionMapper;
    private final KnowledgeGapService knowledgeGapService;
    private final KnowledgeGapMapper knowledgeGapMapper;
    private final RecommendationService recommendationService;
    private final StudentSuccessService studentSuccessService;
    private final AchievementService achievementService;

    public IntelligenceService(AnalyticsService analyticsService, PersonalizationService personalizationService,
                                SelfReflectionService selfReflectionService, ReflectionMapper reflectionMapper,
                                KnowledgeGapService knowledgeGapService, KnowledgeGapMapper knowledgeGapMapper,
                                RecommendationService recommendationService, StudentSuccessService studentSuccessService,
                                AchievementService achievementService) {
        this.analyticsService = analyticsService;
        this.personalizationService = personalizationService;
        this.selfReflectionService = selfReflectionService;
        this.reflectionMapper = reflectionMapper;
        this.knowledgeGapService = knowledgeGapService;
        this.knowledgeGapMapper = knowledgeGapMapper;
        this.recommendationService = recommendationService;
        this.studentSuccessService = studentSuccessService;
        this.achievementService = achievementService;
    }

    public UnifiedStudentIntelligenceProfile studentDashboard(Long studentId) {
        Objects.requireNonNull(studentId, "studentId");

        StudentDashboardResponse academicPerformance = analyticsService.buildStudentDashboard(studentId);
        PersonalizationProfile personalization = personalizationService.preview(studentId);
        ReflectionReport reflectionReport = selfReflectionService.preview(studentId);
        var reflection = reflectionMapper.toDto(reflectionReport);
        KnowledgeGapReport gapReport = knowledgeGapService.preview(studentId);
        KnowledgeGapDTO knowledgeGaps = knowledgeGapMapper.toDto(gapReport);
        RecommendationResult recommendationResult = recommendationService.preview(studentId);
        StudentRiskProfile risk = studentSuccessService.risk(studentId);
        List<Intervention> interventions = studentSuccessService.interventions(studentId);
        List<Achievement> achievements = achievementService.list(studentId);

        UnifiedRecommendation recommendation = toUnifiedRecommendation(recommendationResult, risk);
        double confidence = averageConfidence(personalization, reflectionReport, gapReport, recommendationResult);
        ExplainableIntelligence explanation = buildExplanation(personalization, reflectionReport, gapReport,
                recommendationResult, confidence);

        return new UnifiedStudentIntelligenceProfile(studentId, academicPerformance, personalization, reflection,
                knowledgeGaps, risk, interventions, achievements, recommendation, confidence, explanation,
                LocalDateTime.now());
    }

    private static UnifiedRecommendation toUnifiedRecommendation(RecommendationResult result, StudentRiskProfile risk) {
        String nextLesson = result.recommendedTopics().stream()
                .findFirst().map(TopicRecommendationGenerator.Item::topic).orElse(null);

        String revisionStrategy = result.recommendedRevision().stream()
                .findFirst().map(RevisionRecommendationGenerator.Item::value).orElse(null);

        List<String> personalizedExercises = result.recommendedPractice().stream()
                .map(PracticeRecommendationGenerator.Item::title)
                .toList();

        List<String> resourceSuggestions = result.recommendedResources().stream()
                .map(ResourceRecommendationGenerator.Item::title)
                .toList();

        List<String> interventionSuggestions = new ArrayList<>(resourceSuggestions);
        risk.indicators().forEach(i -> interventionSuggestions.add(i.description()));

        String difficultyAdjustment = result.priority() == RecommendationResult.Priority.HIGH
                ? "Reduce difficulty until mastery stabilizes" : null;

        String teacherRecommendation = risk.atRisk()
                ? "Recommend a check-in: " + result.summary().headline() : null;

        return new UnifiedRecommendation(nextLesson, difficultyAdjustment, revisionStrategy, personalizedExercises,
                interventionSuggestions, teacherRecommendation, "RecommendationService");
    }

    private static double averageConfidence(PersonalizationProfile personalization, ReflectionReport reflection,
                                             KnowledgeGapReport gapReport, RecommendationResult recommendation) {
        double sum = personalization.confidenceScore().value() + reflection.reflectionConfidence().value()
                + gapReport.confidence().value() + recommendation.confidence().value();
        return sum / 4.0;
    }

    private static ExplainableIntelligence buildExplanation(PersonalizationProfile personalization,
                                                              ReflectionReport reflection, KnowledgeGapReport gapReport,
                                                              RecommendationResult recommendation, double confidence) {
        List<String> contributingModules = List.of("PersonalizationService", "SelfReflectionService",
                "KnowledgeGapService", "RecommendationService", "StudentSuccessService");

        List<String> supportingEvidence = new ArrayList<>(List.of(
                personalization.profileSummary().headline(),
                reflection.reflectionSummary().headline(),
                gapReport.summary().headline(),
                recommendation.summary().headline()));

        List<String> alternatives = recommendation.recommendedTopics().stream()
                .skip(1)
                .map(TopicRecommendationGenerator.Item::topic)
                .toList();

        String reason = "Combines academic performance, personalization, self-reflection, knowledge gaps, "
                + "and risk signals into one profile; confidence is the average across the four scored modules.";

        return new ExplainableIntelligence(reason, contributingModules, confidence, supportingEvidence, alternatives);
    }
}
