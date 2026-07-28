package com.smart.tutor.difficulty;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.knowledgegap.KnowledgeGapScore;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.recommendation.RecommendationResult;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record DifficultyContext(
        Long studentId,
        LearningAnalyticsScore.Band analyticsMasteryBand,
        double analyticsMasteryValue,
        LearningAnalyticsScore.Band analyticsVelocityBand,
        double analyticsVelocityValue,
        LearningAnalyticsScore.Band analyticsAccuracyBand,
        double analyticsAccuracyValue,
        LearningAnalyticsScore.Band analyticsEngagementBand,
        double analyticsEngagementValue,
        KnowledgeGapScore.Band gapSeverityBand,
        double gapSeverityValue,
        int gapMasteryGapCount,
        int gapForgottenConceptCount,
        int gapRevisionNeedCount,
        int gapPrerequisiteGapCount,
        RecommendationResult.Priority recommendationPriority,
        String personalizationPreferredDifficulty,
        String personalizationPreferredPace,
        double personalizationConfidenceValue,
        String profileLearningStyle,
        List<String> strongConcepts,
        List<String> weakConcepts,
        List<InteractionSnapshot> interactions,
        List<FeedbackSnapshot> feedbackEntries,
        List<AdaptationSnapshot> adaptations,
        List<TutorSessionSnapshot> tutorSessions) {

    public DifficultyContext {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsMasteryBand, "analyticsMasteryBand");
        Objects.requireNonNull(analyticsVelocityBand, "analyticsVelocityBand");
        Objects.requireNonNull(analyticsAccuracyBand, "analyticsAccuracyBand");
        Objects.requireNonNull(analyticsEngagementBand, "analyticsEngagementBand");
        Objects.requireNonNull(gapSeverityBand, "gapSeverityBand");
        Objects.requireNonNull(recommendationPriority, "recommendationPriority");
        Objects.requireNonNull(personalizationPreferredDifficulty, "personalizationPreferredDifficulty");
        Objects.requireNonNull(personalizationPreferredPace, "personalizationPreferredPace");
        strongConcepts = strongConcepts == null ? List.of() : List.copyOf(strongConcepts);
        weakConcepts = weakConcepts == null ? List.of() : List.copyOf(weakConcepts);
        interactions = interactions == null ? List.of() : List.copyOf(interactions);
        feedbackEntries = feedbackEntries == null ? List.of() : List.copyOf(feedbackEntries);
        adaptations = adaptations == null ? List.of() : List.copyOf(adaptations);
        tutorSessions = tutorSessions == null ? List.of() : List.copyOf(tutorSessions);
    }

    public static DifficultyContext from(Long studentId, LearningAnalyticsReport analyticsReport,
                                          PersonalizationProfile personalizationProfile,
                                          RecommendationResult recommendationResult,
                                          KnowledgeGapReport knowledgeGapReport,
                                          StudentLearningProfile profile,
                                          List<TutorHistory> tutorHistory,
                                          List<InteractionHistory> interactionHistory,
                                          List<FeedbackHistory> feedbackHistory,
                                          List<AdaptationHistory> adaptationHistory) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");
        Objects.requireNonNull(recommendationResult, "recommendationResult");
        Objects.requireNonNull(knowledgeGapReport, "knowledgeGapReport");

        List<InteractionSnapshot> interactions = (interactionHistory == null
                ? List.<InteractionHistory>of() : interactionHistory).stream()
                .sorted(Comparator.comparing(InteractionHistory::getCreatedAt))
                .map(h -> new InteractionSnapshot(h.getLessonType(), h.getCorrectness(), h.getAccuracyScore(),
                        h.getConfidenceScore(), h.getAttemptNumber(), h.getResponseTimeMillis(), h.getCreatedAt()))
                .toList();

        List<FeedbackSnapshot> feedbackEntries = (feedbackHistory == null
                ? List.<FeedbackHistory>of() : feedbackHistory).stream()
                .sorted(Comparator.comparing(FeedbackHistory::getCreatedAt))
                .map(h -> new FeedbackSnapshot(h.getFeedbackType(), h.getFeedbackConfidenceOverall(),
                        h.getCurrentSessionPerformance(), h.getCreatedAt()))
                .toList();

        List<AdaptationSnapshot> adaptations = (adaptationHistory == null
                ? List.<AdaptationHistory>of() : adaptationHistory).stream()
                .sorted(Comparator.comparing(AdaptationHistory::getCreatedAt))
                .map(h -> new AdaptationSnapshot(h.getAdaptationState(), h.getOverallSessionPerformance(),
                        h.getCreatedAt()))
                .toList();

        List<TutorSessionSnapshot> tutorSessions = (tutorHistory == null
                ? List.<TutorHistory>of() : tutorHistory).stream()
                .sorted(Comparator.comparing(TutorHistory::getCreatedAt))
                .map(h -> new TutorSessionSnapshot(h.getTutorSessionId(), h.getFinalStatus(),
                        h.getCompletionPercentage(), h.getStartedAt(), h.getEndedAt()))
                .toList();

        return new DifficultyContext(
                studentId,
                analyticsReport.masteryStatistics().band(),
                analyticsReport.masteryStatistics().value(),
                analyticsReport.learningVelocity().band(),
                analyticsReport.learningVelocity().value(),
                analyticsReport.accuracyStatistics().band(),
                analyticsReport.accuracyStatistics().value(),
                analyticsReport.engagementStatistics().band(),
                analyticsReport.engagementStatistics().value(),
                knowledgeGapReport.severity().band(),
                knowledgeGapReport.severity().value(),
                knowledgeGapReport.masteryGaps().size(),
                knowledgeGapReport.forgottenConcepts().size(),
                knowledgeGapReport.revisionNeeds().size(),
                knowledgeGapReport.prerequisiteGaps().size(),
                recommendationResult.priority(),
                personalizationProfile.preferredDifficulty(),
                personalizationProfile.preferredPace(),
                personalizationProfile.confidenceScore().value(),
                profile == null ? null : profile.getLearningStyle(),
                profile == null ? List.of() : profile.getStrongConcepts(),
                profile == null ? List.of() : profile.getWeakConcepts(),
                interactions,
                feedbackEntries,
                adaptations,
                tutorSessions);
    }

    public record InteractionSnapshot(String lessonType, String correctness, double accuracyScore,
                                       double confidenceScore, int attemptNumber, long responseTimeMillis,
                                       LocalDateTime createdAt) {
    }

    public record FeedbackSnapshot(String feedbackType, double feedbackConfidenceOverall,
                                    double currentSessionPerformance, LocalDateTime createdAt) {
    }

    public record AdaptationSnapshot(String adaptationState, double overallSessionPerformance,
                                      LocalDateTime createdAt) {
    }

    public record TutorSessionSnapshot(String tutorSessionId, String finalStatus, double completionPercentage,
                                        LocalDateTime startedAt, LocalDateTime endedAt) {
    }
}
