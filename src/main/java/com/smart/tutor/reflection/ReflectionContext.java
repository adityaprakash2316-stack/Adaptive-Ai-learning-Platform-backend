package com.smart.tutor.reflection;

import com.smart.tutor.analytics.LearningAnalyticsReport;
import com.smart.tutor.difficulty.DifficultyProfile;
import com.smart.tutor.knowledgegap.KnowledgeGapReport;
import com.smart.tutor.learningpath.LearningPathResult;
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

public record ReflectionContext(
        Long studentId,
        LearningAnalyticsReport analyticsReport,
        PersonalizationProfile personalizationProfile,
        RecommendationResult recommendationResult,
        KnowledgeGapReport knowledgeGapReport,
        DifficultyProfile difficultyProfile,
        LearningPathResult learningPathResult,
        List<TutorSessionSnapshot> tutorSessions,
        List<InteractionSnapshot> interactions,
        List<FeedbackSnapshot> feedbackEntries,
        List<AdaptationSnapshot> adaptations,
        StudentProfileSnapshot studentProfile) {

    public ReflectionContext {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(analyticsReport, "analyticsReport");
        Objects.requireNonNull(personalizationProfile, "personalizationProfile");
        Objects.requireNonNull(recommendationResult, "recommendationResult");
        Objects.requireNonNull(knowledgeGapReport, "knowledgeGapReport");
        Objects.requireNonNull(difficultyProfile, "difficultyProfile");
        Objects.requireNonNull(learningPathResult, "learningPathResult");
        Objects.requireNonNull(studentProfile, "studentProfile");
        tutorSessions = tutorSessions == null ? List.of() : List.copyOf(tutorSessions);
        interactions = interactions == null ? List.of() : List.copyOf(interactions);
        feedbackEntries = feedbackEntries == null ? List.of() : List.copyOf(feedbackEntries);
        adaptations = adaptations == null ? List.of() : List.copyOf(adaptations);
    }

    public static ReflectionContext from(Long studentId,
                                          LearningAnalyticsReport analyticsReport,
                                          PersonalizationProfile personalizationProfile,
                                          RecommendationResult recommendationResult,
                                          KnowledgeGapReport knowledgeGapReport,
                                          DifficultyProfile difficultyProfile,
                                          LearningPathResult learningPathResult,
                                          StudentLearningProfile studentLearningProfile,
                                          List<TutorHistory> tutorHistory,
                                          List<InteractionHistory> interactionHistory,
                                          List<FeedbackHistory> feedbackHistory,
                                          List<AdaptationHistory> adaptationHistory) {
        Objects.requireNonNull(studentId, "studentId");

        List<TutorSessionSnapshot> tutorSessions = (tutorHistory == null ? List.<TutorHistory>of() : tutorHistory)
                .stream()
                .sorted(Comparator.comparing(TutorHistory::getCreatedAt))
                .map(h -> new TutorSessionSnapshot(h.getTutorSessionId(), h.getFinalStatus(),
                        h.getCompletionPercentage(), h.getStartedAt(), h.getEndedAt(), h.getCreatedAt()))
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

        StudentProfileSnapshot studentProfile = new StudentProfileSnapshot(
                studentLearningProfile == null || studentLearningProfile.getMotivationScore() == null
                        ? 0.0 : studentLearningProfile.getMotivationScore(),
                studentLearningProfile == null || studentLearningProfile.getPersistenceScore() == null
                        ? 0.0 : studentLearningProfile.getPersistenceScore(),
                studentLearningProfile == null || studentLearningProfile.getLearningVelocity() == null
                        ? 0.0 : studentLearningProfile.getLearningVelocity(),
                studentLearningProfile == null || studentLearningProfile.getMasteryTrend() == null
                        ? 0.0 : studentLearningProfile.getMasteryTrend(),
                studentLearningProfile == null || studentLearningProfile.getConfidenceTrend() == null
                        ? 0.0 : studentLearningProfile.getConfidenceTrend(),
                studentLearningProfile == null || studentLearningProfile.getMemoryRetentionScore() == null
                        ? 0.0 : studentLearningProfile.getMemoryRetentionScore(),
                studentLearningProfile == null || studentLearningProfile.getForgettingRate() == null
                        ? 0.0 : studentLearningProfile.getForgettingRate(),
                studentLearningProfile == null || studentLearningProfile.getStudyFrequency() == null
                        ? 0.0 : studentLearningProfile.getStudyFrequency(),
                studentLearningProfile == null || studentLearningProfile.getAverageQuizScore() == null
                        ? 0.0 : studentLearningProfile.getAverageQuizScore(),
                studentLearningProfile == null || studentLearningProfile.getAverageVerificationScore() == null
                        ? 0.0 : studentLearningProfile.getAverageVerificationScore());

        return new ReflectionContext(studentId, analyticsReport, personalizationProfile, recommendationResult,
                knowledgeGapReport, difficultyProfile, learningPathResult, tutorSessions, interactions,
                feedbackEntries, adaptations, studentProfile);
    }

    public record TutorSessionSnapshot(String tutorSessionId, String finalStatus, double completionPercentage,
                                        LocalDateTime startedAt, LocalDateTime endedAt, LocalDateTime createdAt) {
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

    public record StudentProfileSnapshot(double motivationScore, double persistenceScore, double learningVelocity,
                                          double masteryTrend, double confidenceTrend, double memoryRetentionScore,
                                          double forgettingRate, double studyFrequency, double averageQuizScore,
                                          double averageVerificationScore) {
    }
}
