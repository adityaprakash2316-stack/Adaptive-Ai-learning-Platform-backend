package com.smart.tutor.adaptation;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AdaptationManager {

    private final AdaptationAnalyzer analyzer;
    private final LearningProfileUpdater learningProfileUpdater;
    private final MemoryUpdater memoryUpdater;
    private final KnowledgeGraphUpdater knowledgeGraphUpdater;
    private final BehaviorTimelineUpdater behaviorTimelineUpdater;
    private final FeatureStoreUpdater featureStoreUpdater;

    public AdaptationManager(AdaptationAnalyzer analyzer,
                              LearningProfileUpdater learningProfileUpdater,
                              MemoryUpdater memoryUpdater,
                              KnowledgeGraphUpdater knowledgeGraphUpdater,
                              BehaviorTimelineUpdater behaviorTimelineUpdater,
                              FeatureStoreUpdater featureStoreUpdater) {
        this.analyzer = analyzer;
        this.learningProfileUpdater = learningProfileUpdater;
        this.memoryUpdater = memoryUpdater;
        this.knowledgeGraphUpdater = knowledgeGraphUpdater;
        this.behaviorTimelineUpdater = behaviorTimelineUpdater;
        this.featureStoreUpdater = featureStoreUpdater;
    }

    public AdaptationDecision process(AdaptationContext context) {
        Objects.requireNonNull(context, "context");

        AdaptationProfile profile = analyzer.analyze(context);
        LearningProfileUpdater.ProfileChanges profileChanges = learningProfileUpdater.update(context, profile);
        MemoryUpdater.MemorySummary memorySummary = memoryUpdater.update(context, profile);
        KnowledgeGraphUpdater.GraphChanges graphChanges = knowledgeGraphUpdater.update(context, profile);
        BehaviorTimelineUpdater.TimelineEntry timelineEntry = behaviorTimelineUpdater.update(context, profile);
        FeatureStoreUpdater.FeatureUpdate featureUpdate = featureStoreUpdater.update(context, profile, timelineEntry);

        AdaptationSummary summary = buildSummary(profile);

        return new AdaptationDecision(profile, profileChanges, memorySummary, graphChanges, timelineEntry,
                featureUpdate, summary);
    }

    private AdaptationSummary buildSummary(AdaptationProfile profile) {
        String headline = switch (profile.state()) {
            case STRUGGLING -> "Student profile updated after a struggling session.";
            case DEVELOPING -> "Student profile updated after a developing session.";
            case PROGRESSING -> "Student profile updated after a steady session.";
            case PROFICIENT -> "Student profile updated after a proficient session.";
            case EXCELLING -> "Student profile updated after an excelling session.";
        };
        java.util.List<String> highlights = new java.util.ArrayList<>();
        highlights.add("Overall session performance: " + Math.round(profile.overallSessionPerformance() * 100) + "%");
        highlights.add(profile.strengths().size() + " concept(s) reinforced");
        highlights.add(profile.improvementAreas().size() + " concept(s) flagged for follow-up");
        return AdaptationSummary.of(headline, highlights);
    }

    public record AdaptationDecision(
            AdaptationProfile profile,
            LearningProfileUpdater.ProfileChanges profileChanges,
            MemoryUpdater.MemorySummary memorySummary,
            KnowledgeGraphUpdater.GraphChanges graphChanges,
            BehaviorTimelineUpdater.TimelineEntry timelineEntry,
            FeatureStoreUpdater.FeatureUpdate featureUpdate,
            AdaptationSummary summary) {
    }
}
