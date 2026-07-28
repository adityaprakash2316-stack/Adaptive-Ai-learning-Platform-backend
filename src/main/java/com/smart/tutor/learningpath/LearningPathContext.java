package com.smart.tutor.learningpath;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.difficulty.DifficultyLevel;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationResult;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record LearningPathContext(
        Long studentId,
        LearningAnalyticsScore.Band analyticsMasteryBand,
        double analyticsMasteryValue,
        double analyticsVelocityValue,
        double analyticsAccuracyValue,
        double analyticsEngagementValue,
        String personalizationPreferredPace,
        String personalizationPreferredDifficulty,
        int personalizationPreferredSessionDurationMinutes,
        String personalizationMotivationPattern,
        RecommendationResult.Priority recommendationPriority,
        List<String> recommendedTopicNames,
        List<String> recommendedRevisionNames,
        KnowledgeGapScore.Band gapSeverityBand,
        double gapSeverityValue,
        List<String> gapWeakConceptNames,
        List<String> gapMissingConceptNames,
        DifficultyLevel difficultyRecommendedLevel,
        double difficultyChallengeScoreValue,
        List<String> strongConcepts,
        List<String> weakConcepts,
        Double profileLearningVelocity,
        Double profileStudyFrequency,
        int completedTutorSessionCount,
        List<String> recentAdaptationStates) {

    public LearningPathContext {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsMasteryBand, "analyticsMasteryBand");
        Objects.requireNonNull(personalizationPreferredPace, "personalizationPreferredPace");
        Objects.requireNonNull(personalizationPreferredDifficulty, "personalizationPreferredDifficulty");
        Objects.requireNonNull(recommendationPriority, "recommendationPriority");
        Objects.requireNonNull(gapSeverityBand, "gapSeverityBand");
        Objects.requireNonNull(difficultyRecommendedLevel, "difficultyRecommendedLevel");
        recommendedTopicNames = recommendedTopicNames == null ? List.of() : List.copyOf(recommendedTopicNames);
        recommendedRevisionNames = recommendedRevisionNames == null ? List.of() : List.copyOf(recommendedRevisionNames);
        gapWeakConceptNames = gapWeakConceptNames == null ? List.of() : List.copyOf(gapWeakConceptNames);
        gapMissingConceptNames = gapMissingConceptNames == null ? List.of() : List.copyOf(gapMissingConceptNames);
        strongConcepts = strongConcepts == null ? List.of() : List.copyOf(strongConcepts);
        weakConcepts = weakConcepts == null ? List.of() : List.copyOf(weakConcepts);
        recentAdaptationStates = recentAdaptationStates == null ? List.of() : List.copyOf(recentAdaptationStates);
    }

    public static LearningPathContext from(Long studentId, LearningAnalyticsReport analyticsReport,
                                            PersonalizationProfile personalizationProfile,
                                            RecommendationResult recommendationResult,
                                            KnowledgeGapReport knowledgeGapReport,
                                            DifficultyProfile difficultyProfile,
                                            StudentLearningProfile profile,
                                            List<TutorHistory> tutorHistory,
                                            List<AdaptationHistory> adaptationHistory) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");
        Objects.requireNonNull(recommendationResult, "recommendationResult");
        Objects.requireNonNull(knowledgeGapReport, "knowledgeGapReport");
        Objects.requireNonNull(difficultyProfile, "difficultyProfile");

        List<String> recommendedTopicNames = recommendationResult.recommendedTopics().stream()
                .map(item -> item.topic())
                .toList();
        List<String> recommendedRevisionNames = recommendationResult.recommendedRevision().stream()
                .map(item -> item.value())
                .toList();
        List<String> gapWeakConceptNames = knowledgeGapReport.weakConcepts().stream()
                .map(gap -> gap.conceptName())
                .toList();
        List<String> gapMissingConceptNames = knowledgeGapReport.missingConcepts().stream()
                .map(gap -> gap.conceptName())
                .toList();

        int completedTutorSessionCount = (int) (tutorHistory == null ? 0 : tutorHistory.stream()
                .filter(h -> "COMPLETED".equalsIgnoreCase(h.getFinalStatus()))
                .count());

        List<String> recentAdaptationStates = (adaptationHistory == null ? List.<AdaptationHistory>of()
                : adaptationHistory).stream()
                .sorted(Comparator.comparing(AdaptationHistory::getCreatedAt))
                .map(AdaptationHistory::getAdaptationState)
                .toList();

        return new LearningPathContext(
                studentId,
                analyticsReport.masteryStatistics().band(),
                analyticsReport.masteryStatistics().value(),
                analyticsReport.learningVelocity().value(),
                analyticsReport.accuracyStatistics().value(),
                analyticsReport.engagementStatistics().value(),
                personalizationProfile.preferredPace(),
                personalizationProfile.preferredDifficulty(),
                personalizationProfile.preferredSessionDurationMinutes(),
                personalizationProfile.motivationPattern(),
                recommendationResult.priority(),
                recommendedTopicNames,
                recommendedRevisionNames,
                knowledgeGapReport.severity().band(),
                knowledgeGapReport.severity().value(),
                gapWeakConceptNames,
                gapMissingConceptNames,
                difficultyProfile.recommendedDifficulty(),
                difficultyProfile.challengeScore().value(),
                profile == null ? List.of() : profile.getStrongConcepts(),
                profile == null ? List.of() : profile.getWeakConcepts(),
                profile == null ? null : profile.getLearningVelocity(),
                profile == null ? null : profile.getStudyFrequency(),
                completedTutorSessionCount,
                recentAdaptationStates);
    }
}
