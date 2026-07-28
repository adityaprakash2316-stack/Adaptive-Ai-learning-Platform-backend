package com.smart.tutor.adaptation;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ContinuousAdaptationEngine {

    private final AdaptationManager adaptationManager;

    public ContinuousAdaptationEngine(AdaptationManager adaptationManager) {
        this.adaptationManager = adaptationManager;
    }

    public Outcome adapt(AdaptationContext context) {
        Objects.requireNonNull(context, "context");
        AdaptationManager.AdaptationDecision decision = adaptationManager.process(context);
        return new Outcome(decision.profile(), decision.profileChanges(), decision.memorySummary(),
                decision.graphChanges(), decision.timelineEntry(), decision.featureUpdate(), decision.summary());
    }

    public record Outcome(
            AdaptationProfile profile,
            LearningProfileUpdater.ProfileChanges profileChanges,
            MemoryUpdater.MemorySummary memorySummary,
            KnowledgeGraphUpdater.GraphChanges graphChanges,
            BehaviorTimelineUpdater.TimelineEntry timelineEntry,
            FeatureStoreUpdater.FeatureUpdate featureUpdate,
            AdaptationSummary summary) {

        public Outcome {
            Objects.requireNonNull(profile, "profile");
            Objects.requireNonNull(profileChanges, "profileChanges");
            Objects.requireNonNull(memorySummary, "memorySummary");
            Objects.requireNonNull(graphChanges, "graphChanges");
            Objects.requireNonNull(timelineEntry, "timelineEntry");
            Objects.requireNonNull(featureUpdate, "featureUpdate");
            Objects.requireNonNull(summary, "summary");
        }
    }
}
