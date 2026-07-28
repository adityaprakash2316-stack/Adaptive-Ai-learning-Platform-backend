package com.smart.tutor.personalization;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.analytics.LearningAnalyticsScore;
import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record PersonalizationContext(
        Long studentId,
        String profileLearningStyle,
        double motivationScore,
        double persistenceScore,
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
        List<BehaviorSnapshot> behaviorTimeline,
        LearningAnalyticsScore.Band analyticsVelocityBand,
        LearningAnalyticsScore.Band analyticsMasteryBand,
        LearningAnalyticsScore.Band analyticsEngagementBand,
        LearningAnalyticsScore.Band analyticsAccuracyBand,
        int analyticsInsightCount) {

    public PersonalizationContext {
        Objects.requireNonNull(studentId, "studentId");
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
        behaviorTimeline = behaviorTimeline == null ? List.of() : List.copyOf(behaviorTimeline);
    }

    public static PersonalizationContext from(Long studentId, LearningAnalyticsReport analyticsReport,
                                               StudentLearningProfile profile,
                                               List<TutorHistory> tutorHistory,
                                               List<InteractionHistory> interactionHistory,
                                               List<FeedbackHistory> feedbackHistory,
                                               List<AdaptationHistory> adaptationHistory,
                                               List<StudentBehavior> behaviorHistory) {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");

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
                        h.getConfidenceScore(), h.getEngagementScore(), h.getParticipationScore(),
                        h.getCompletionScore(), h.getAttemptNumber(), h.getResponseTimeMillis(), h.getCreatedAt()))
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

        List<BehaviorSnapshot> behaviorTimeline = (behaviorHistory == null
                ? List.<StudentBehavior>of() : behaviorHistory).stream()
                .sorted(Comparator.comparing(StudentBehavior::getTimestamp))
                .map(b -> new BehaviorSnapshot(b.getMasteryScore(), b.getConfidenceScore(), b.getHintLevel(),
                        b.getTimeSpentSeconds(), b.getBehaviorPrediction(), b.getTimestamp()))
                .toList();

        return new PersonalizationContext(
                studentId,
                profile == null ? null : profile.getLearningStyle(),
                profile == null || profile.getMotivationScore() == null ? 0.0 : profile.getMotivationScore(),
                profile == null || profile.getPersistenceScore() == null ? 0.0 : profile.getPersistenceScore(),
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
                behaviorTimeline,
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
                                       double confidenceScore, double engagementScore, double participationScore,
                                       double completionScore, int attemptNumber, long responseTimeMillis,
                                       LocalDateTime createdAt) {
    }

    public record FeedbackSnapshot(String feedbackType, double feedbackConfidenceOverall,
                                    double currentSessionPerformance, LocalDateTime createdAt) {
    }

    public record AdaptationSnapshot(String adaptationState, double overallSessionPerformance,
                                      LocalDateTime createdAt) {
    }

    public record BehaviorSnapshot(Double masteryScore, Double confidenceScore, Integer hintLevel,
                                    Integer timeSpentSeconds, String behaviorPrediction, LocalDateTime timestamp) {
    }
}
