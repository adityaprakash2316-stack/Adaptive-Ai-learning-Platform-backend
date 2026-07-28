package com.smart.tutor.knowledgegap;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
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

public record KnowledgeGapContext(
        Long studentId,
        String personalizationDifficulty,
        String personalizationRevisionFrequency,
        String personalizationAssessmentStyle,
        RecommendationResult.Priority recommendationPriority,
        List<String> recommendationWeakTopics,
        String profileLearningStyle,
        List<String> strongConcepts,
        List<String> weakConcepts,
        List<InteractionSnapshot> interactions,
        List<FeedbackSnapshot> feedbackEntries,
        List<AdaptationSnapshot> adaptations,
        List<TutorSessionSnapshot> tutorSessions,
        LearningAnalyticsScore.Band analyticsMasteryBand,
        LearningAnalyticsScore.Band analyticsAccuracyBand,
        LearningAnalyticsScore.Band analyticsEngagementBand,
        LearningAnalyticsScore.Band analyticsVelocityBand,
        int analyticsInsightCount) {

    public KnowledgeGapContext {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(personalizationDifficulty, "personalizationDifficulty");
        Objects.requireNonNull(personalizationRevisionFrequency, "personalizationRevisionFrequency");
        Objects.requireNonNull(personalizationAssessmentStyle, "personalizationAssessmentStyle");
        Objects.requireNonNull(recommendationPriority, "recommendationPriority");
        Objects.requireNonNull(analyticsMasteryBand, "analyticsMasteryBand");
        Objects.requireNonNull(analyticsAccuracyBand, "analyticsAccuracyBand");
        Objects.requireNonNull(analyticsEngagementBand, "analyticsEngagementBand");
        Objects.requireNonNull(analyticsVelocityBand, "analyticsVelocityBand");
        recommendationWeakTopics = recommendationWeakTopics == null ? List.of() : List.copyOf(recommendationWeakTopics);
        strongConcepts = strongConcepts == null ? List.of() : List.copyOf(strongConcepts);
        weakConcepts = weakConcepts == null ? List.of() : List.copyOf(weakConcepts);
        interactions = interactions == null ? List.of() : List.copyOf(interactions);
        feedbackEntries = feedbackEntries == null ? List.of() : List.copyOf(feedbackEntries);
        adaptations = adaptations == null ? List.of() : List.copyOf(adaptations);
        tutorSessions = tutorSessions == null ? List.of() : List.copyOf(tutorSessions);
    }

    public static KnowledgeGapContext from(Long studentId, LearningAnalyticsReport analyticsReport,
                                            PersonalizationProfile personalizationProfile,
                                            RecommendationResult recommendationResult,
                                            StudentLearningProfile profile,
                                            List<TutorHistory> tutorHistory,
                                            List<InteractionHistory> interactionHistory,
                                            List<FeedbackHistory> feedbackHistory,
                                            List<AdaptationHistory> adaptationHistory) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");
        Objects.requireNonNull(recommendationResult, "recommendationResult");

        List<InteractionSnapshot> interactions = (interactionHistory == null
                ? List.<InteractionHistory>of() : interactionHistory).stream()
                .sorted(Comparator.comparing(InteractionHistory::getCreatedAt))
                .map(h -> new InteractionSnapshot(h.getLessonType(), h.getCorrectness(), h.getAccuracyScore(),
                        h.getConfidenceScore(), h.getAttemptNumber(), h.getCreatedAt()))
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

        List<String> recommendationWeakTopics = recommendationResult.recommendedTopics().stream()
                .filter(item -> item.type().name().equals("REVISION_TOPIC"))
                .map(item -> item.topic())
                .toList();

        return new KnowledgeGapContext(
                studentId,
                personalizationProfile.preferredDifficulty(),
                personalizationProfile.preferredRevisionFrequency(),
                personalizationProfile.preferredAssessmentStyle(),
                recommendationResult.priority(),
                recommendationWeakTopics,
                profile == null ? null : profile.getLearningStyle(),
                profile == null ? List.of() : profile.getStrongConcepts(),
                profile == null ? List.of() : profile.getWeakConcepts(),
                interactions,
                feedbackEntries,
                adaptations,
                tutorSessions,
                analyticsReport.masteryStatistics().band(),
                analyticsReport.accuracyStatistics().band(),
                analyticsReport.engagementStatistics().band(),
                analyticsReport.learningVelocity().band(),
                analyticsReport.insights().size());
    }

    public record InteractionSnapshot(String lessonType, String correctness, double accuracyScore,
                                       double confidenceScore, int attemptNumber, LocalDateTime createdAt) {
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
