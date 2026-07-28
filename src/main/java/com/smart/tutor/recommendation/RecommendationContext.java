package com.smart.tutor.recommendation;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.personalization.PersonalizationProfile;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record RecommendationContext(
        Long studentId,
        String personalizationLearningStyle,
        String personalizationPace,
        String personalizationDifficulty,
        String personalizationExplanationStyle,
        String personalizationExampleType,
        String personalizationRevisionFrequency,
        String personalizationAssessmentStyle,
        String personalizationInteractionStyle,
        String personalizationMotivationPattern,
        double personalizationConfidenceValue,
        String profileLearningStyle,
        double averageHintUsage,
        double averageAttempts,
        double studyFrequency,
        String favoriteExampleType,
        List<String> strongConcepts,
        List<String> weakConcepts,
        List<TutorSessionSnapshot> tutorSessions,
        List<InteractionSnapshot> interactions,
        List<FeedbackSnapshot> feedbackEntries,
        List<AdaptationSnapshot> adaptations,
        LearningAnalyticsScore.Band analyticsVelocityBand,
        LearningAnalyticsScore.Band analyticsMasteryBand,
        LearningAnalyticsScore.Band analyticsEngagementBand,
        LearningAnalyticsScore.Band analyticsAccuracyBand,
        int analyticsInsightCount) {

    public RecommendationContext {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(personalizationLearningStyle, "personalizationLearningStyle");
        Objects.requireNonNull(personalizationPace, "personalizationPace");
        Objects.requireNonNull(personalizationDifficulty, "personalizationDifficulty");
        Objects.requireNonNull(personalizationExplanationStyle, "personalizationExplanationStyle");
        Objects.requireNonNull(personalizationExampleType, "personalizationExampleType");
        Objects.requireNonNull(personalizationRevisionFrequency, "personalizationRevisionFrequency");
        Objects.requireNonNull(personalizationAssessmentStyle, "personalizationAssessmentStyle");
        Objects.requireNonNull(personalizationInteractionStyle, "personalizationInteractionStyle");
        Objects.requireNonNull(personalizationMotivationPattern, "personalizationMotivationPattern");
        Objects.requireNonNull(analyticsVelocityBand, "analyticsVelocityBand");
        Objects.requireNonNull(analyticsMasteryBand, "analyticsMasteryBand");
        Objects.requireNonNull(analyticsEngagementBand, "analyticsEngagementBand");
        Objects.requireNonNull(analyticsAccuracyBand, "analyticsAccuracyBand");
        strongConcepts = strongConcepts == null ? List.of() : List.copyOf(strongConcepts);
        weakConcepts = weakConcepts == null ? List.of() : List.copyOf(weakConcepts);
        tutorSessions = tutorSessions == null ? List.of() : List.copyOf(tutorSessions);
        interactions = interactions == null ? List.of() : List.copyOf(interactions);
        feedbackEntries = feedbackEntries == null ? List.of() : List.copyOf(feedbackEntries);
        adaptations = adaptations == null ? List.of() : List.copyOf(adaptations);
    }

    public static RecommendationContext from(Long studentId, LearningAnalyticsReport analyticsReport,
                                              PersonalizationProfile personalizationProfile,
                                              StudentLearningProfile profile,
                                              List<TutorHistory> tutorHistory,
                                              List<InteractionHistory> interactionHistory,
                                              List<FeedbackHistory> feedbackHistory,
                                              List<AdaptationHistory> adaptationHistory) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");

        List<TutorSessionSnapshot> tutorSessions = (tutorHistory == null ? List.<TutorHistory>of() : tutorHistory)
                .stream()
                .sorted(Comparator.comparing(TutorHistory::getCreatedAt))
                .map(h -> new TutorSessionSnapshot(h.getTutorSessionId(), h.getFinalStatus(),
                        h.getCompletionPercentage(), h.getStartedAt(), h.getEndedAt()))
                .toList();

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

        return new RecommendationContext(
                studentId,
                personalizationProfile.learningStyle(),
                personalizationProfile.preferredPace(),
                personalizationProfile.preferredDifficulty(),
                personalizationProfile.preferredExplanationStyle(),
                personalizationProfile.preferredExampleType(),
                personalizationProfile.preferredRevisionFrequency(),
                personalizationProfile.preferredAssessmentStyle(),
                personalizationProfile.preferredInteractionStyle(),
                personalizationProfile.motivationPattern(),
                personalizationProfile.confidenceScore().value(),
                profile == null ? null : profile.getLearningStyle(),
                profile == null || profile.getAverageHintUsage() == null ? 0.0 : profile.getAverageHintUsage(),
                profile == null || profile.getAverageAttempts() == null ? 0.0 : profile.getAverageAttempts(),
                profile == null || profile.getStudyFrequency() == null ? 0.0 : profile.getStudyFrequency(),
                profile == null ? null : profile.getFavoriteExampleType(),
                profile == null ? List.of() : profile.getStrongConcepts(),
                profile == null ? List.of() : profile.getWeakConcepts(),
                tutorSessions,
                interactions,
                feedbackEntries,
                adaptations,
                analyticsReport.learningVelocity().band(),
                analyticsReport.masteryStatistics().band(),
                analyticsReport.engagementStatistics().band(),
                analyticsReport.accuracyStatistics().band(),
                analyticsReport.insights().size());
    }

    public record TutorSessionSnapshot(String tutorSessionId, String finalStatus, double completionPercentage,
                                        LocalDateTime startedAt, LocalDateTime endedAt) {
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
}
