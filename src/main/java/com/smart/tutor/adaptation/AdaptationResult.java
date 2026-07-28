package com.smart.tutor.adaptation;

import java.time.LocalDateTime;
import java.util.Objects;

public record AdaptationResult(
        String adaptationId,
        LearningProfileUpdater.ProfileChanges updatedLearningProfile,
        MemoryUpdater.MemorySummary updatedMemorySummary,
        KnowledgeGraphUpdater.GraphChanges knowledgeGraphChanges,
        BehaviorTimelineUpdater.TimelineEntry behaviorUpdates,
        FeatureStoreUpdater.FeatureUpdate featureUpdates,
        AdaptationSummary adaptationSummary,
        LocalDateTime timestamp,
        Long studentId,
        String tutorSessionId) {

    public AdaptationResult {
        Objects.requireNonNull(adaptationId, "adaptationId");
        Objects.requireNonNull(updatedLearningProfile, "updatedLearningProfile");
        Objects.requireNonNull(updatedMemorySummary, "updatedMemorySummary");
        Objects.requireNonNull(knowledgeGraphChanges, "knowledgeGraphChanges");
        Objects.requireNonNull(behaviorUpdates, "behaviorUpdates");
        Objects.requireNonNull(featureUpdates, "featureUpdates");
        Objects.requireNonNull(adaptationSummary, "adaptationSummary");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
    }

    public static AdaptationResult of(String adaptationId, LearningProfileUpdater.ProfileChanges updatedLearningProfile,
                                       MemoryUpdater.MemorySummary updatedMemorySummary,
                                       KnowledgeGraphUpdater.GraphChanges knowledgeGraphChanges,
                                       BehaviorTimelineUpdater.TimelineEntry behaviorUpdates,
                                       FeatureStoreUpdater.FeatureUpdate featureUpdates,
                                       AdaptationSummary adaptationSummary,
                                       Long studentId, String tutorSessionId) {
        return new AdaptationResult(adaptationId, updatedLearningProfile, updatedMemorySummary, knowledgeGraphChanges,
                behaviorUpdates, featureUpdates, adaptationSummary, LocalDateTime.now(), studentId, tutorSessionId);
    }
}
