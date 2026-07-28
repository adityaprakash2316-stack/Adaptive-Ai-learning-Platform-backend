package com.smart.tutor.analytics;

import com.smart.tutor.model.AdaptationHistory;
import com.smart.tutor.model.FeedbackHistory;
import com.smart.tutor.model.InteractionHistory;
import com.smart.tutor.model.LearningDiagnosisHistory;
import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.model.StudentLearningProfile;
import com.smart.tutor.model.TutorHistory;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record LearningAnalyticsContext(
        Long studentId,
        String learningStyle,
        double motivationScore,
        double persistenceScore,
        List<String> strongConcepts,
        List<String> weakConcepts,
        List<TutorSessionSnapshot> tutorSessions,
        List<InteractionSnapshot> interactions,
        List<FeedbackSnapshot> feedbackEntries,
        List<AdaptationSnapshot> adaptations,
        List<DiagnosisSnapshot> diagnoses,
        List<BehaviorSnapshot> behaviorTimeline) {

    public LearningAnalyticsContext {
        Objects.requireNonNull(studentId, "studentId");
        strongConcepts = strongConcepts == null ? List.of() : List.copyOf(strongConcepts);
        weakConcepts = weakConcepts == null ? List.of() : List.copyOf(weakConcepts);
        tutorSessions = tutorSessions == null ? List.of() : List.copyOf(tutorSessions);
        interactions = interactions == null ? List.of() : List.copyOf(interactions);
        feedbackEntries = feedbackEntries == null ? List.of() : List.copyOf(feedbackEntries);
        adaptations = adaptations == null ? List.of() : List.copyOf(adaptations);
        diagnoses = diagnoses == null ? List.of() : List.copyOf(diagnoses);
        behaviorTimeline = behaviorTimeline == null ? List.of() : List.copyOf(behaviorTimeline);
    }

    public static LearningAnalyticsContext from(Long studentId, StudentLearningProfile profile,
                                                 List<TutorHistory> tutorHistory,
                                                 List<InteractionHistory> interactionHistory,
                                                 List<FeedbackHistory> feedbackHistory,
                                                 List<AdaptationHistory> adaptationHistory,
                                                 List<LearningDiagnosisHistory> diagnosisHistory,
                                                 List<StudentBehavior> behaviorHistory) {
        Objects.requireNonNull(studentId, "studentId");

        List<TutorSessionSnapshot> tutorSessions = (tutorHistory == null ? List.<TutorHistory>of() : tutorHistory)
                .stream()
                .sorted(Comparator.comparing(TutorHistory::getCreatedAt))
                .map(h -> new TutorSessionSnapshot(h.getTutorSessionId(), h.getFinalStatus(),
                        h.getCompletionPercentage(), h.getStartedAt(), h.getEndedAt()))
                .toList();

        List<InteractionSnapshot> interactions = (interactionHistory == null
                ? List.<InteractionHistory>of() : interactionHistory).stream()
                .sorted(Comparator.comparing(InteractionHistory::getCreatedAt))
                .map(h -> new InteractionSnapshot(h.getAccuracyScore(), h.getConfidenceScore(),
                        h.getEngagementScore(), h.getParticipationScore(), h.getCompletionScore(),
                        h.getCorrectness(), h.getLessonType(), h.getCreatedAt()))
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
                        h.getStrengths(), h.getImprovementAreas(), h.getCreatedAt()))
                .toList();

        List<DiagnosisSnapshot> diagnoses = (diagnosisHistory == null
                ? List.<LearningDiagnosisHistory>of() : diagnosisHistory).stream()
                .sorted(Comparator.comparing(LearningDiagnosisHistory::getCreatedAt))
                .map(h -> new DiagnosisSnapshot(h.getRetentionStatus(), h.getLearningStability(),
                        h.getLearningMomentum(), h.getConfidenceOverall(), h.getCreatedAt()))
                .toList();

        List<BehaviorSnapshot> behaviorTimeline = (behaviorHistory == null
                ? List.<StudentBehavior>of() : behaviorHistory).stream()
                .sorted(Comparator.comparing(StudentBehavior::getTimestamp))
                .map(b -> new BehaviorSnapshot(b.getMasteryScore(), b.getConfidenceScore(),
                        b.getBehaviorPrediction(), b.getTimestamp()))
                .toList();

        return new LearningAnalyticsContext(
                studentId,
                profile == null ? null : profile.getLearningStyle(),
                profile == null || profile.getMotivationScore() == null ? 0.0 : profile.getMotivationScore(),
                profile == null || profile.getPersistenceScore() == null ? 0.0 : profile.getPersistenceScore(),
                profile == null ? List.of() : profile.getStrongConcepts(),
                profile == null ? List.of() : profile.getWeakConcepts(),
                tutorSessions,
                interactions,
                feedbackEntries,
                adaptations,
                diagnoses,
                behaviorTimeline);
    }

    public record TutorSessionSnapshot(String tutorSessionId, String finalStatus, double completionPercentage,
                                        LocalDateTime startedAt, LocalDateTime endedAt) {
    }

    public record InteractionSnapshot(double accuracyScore, double confidenceScore, double engagementScore,
                                       double participationScore, double completionScore, String correctness,
                                       String lessonType, LocalDateTime createdAt) {
    }

    public record FeedbackSnapshot(String feedbackType, double feedbackConfidenceOverall,
                                    double currentSessionPerformance, LocalDateTime createdAt) {
    }

    public record AdaptationSnapshot(String adaptationState, double overallSessionPerformance,
                                      List<String> strengths, List<String> improvementAreas,
                                      LocalDateTime createdAt) {
    }

    public record DiagnosisSnapshot(String retentionStatus, String learningStability, String learningMomentum,
                                     double confidenceOverall, LocalDateTime createdAt) {
    }

    public record BehaviorSnapshot(Double masteryScore, Double confidenceScore, String behaviorPrediction,
                                    LocalDateTime timestamp) {
    }
}
