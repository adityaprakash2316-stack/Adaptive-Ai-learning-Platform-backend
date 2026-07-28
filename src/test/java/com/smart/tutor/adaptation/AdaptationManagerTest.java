package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdaptationManagerTest {

    @Mock
    private AdaptationAnalyzer analyzer;
    @Mock
    private LearningProfileUpdater learningProfileUpdater;
    @Mock
    private MemoryUpdater memoryUpdater;
    @Mock
    private KnowledgeGraphUpdater knowledgeGraphUpdater;
    @Mock
    private BehaviorTimelineUpdater behaviorTimelineUpdater;
    @Mock
    private FeatureStoreUpdater featureStoreUpdater;

    private AdaptationManager manager;

    @BeforeEach
    void setUp() {
        manager = new AdaptationManager(analyzer, learningProfileUpdater, memoryUpdater, knowledgeGraphUpdater,
                behaviorTimelineUpdater, featureStoreUpdater);
    }

    private AdaptationContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of("strength"), List.of("weakness"),
                10, 5, 0.5, 6, 4, 3, TutorStatus.RUNNING, 15L);
    }

    private AdaptationProfile profile() {
        return new AdaptationProfile(0.8, 0.8, 0.8, 0.8, 0.8, AdaptationState.PROFICIENT,
                List.of("strength"), List.of("weakness"), List.of());
    }

    @Test
    void processCallsAnalyzerThenAllFiveUpdatersAndAssemblesDecision() {
        AdaptationProfile profile = profile();
        LearningProfileUpdater.ProfileChanges profileChanges = new LearningProfileUpdater.ProfileChanges(
                10L, "DEEP_LEARNER", 0.5, 0.6, 0.5, 0.6, List.of("strength"), List.of("weakness"));
        MemoryUpdater.MemorySummary memorySummary = new MemoryUpdater.MemorySummary(10L, "tutor-1",
                AdaptationState.PROFICIENT, 0.8, List.of("strength"), List.of("weakness"), 6, 4);
        KnowledgeGraphUpdater.GraphChanges graphChanges = new KnowledgeGraphUpdater.GraphChanges(10L,
                List.of("strength"), List.of("weakness"), 2);
        BehaviorTimelineUpdater.TimelineEntry timelineEntry = new BehaviorTimelineUpdater.TimelineEntry(99L, 10L,
                "tutor-1", AdaptationState.PROFICIENT, 0.8, LocalDateTime.now());
        FeatureStoreUpdater.FeatureUpdate featureUpdate = new FeatureStoreUpdater.FeatureUpdate(10L, 5L,
                List.of("overallSessionPerformance"), 1.0);

        when(analyzer.analyze(any(AdaptationContext.class))).thenReturn(profile);
        when(learningProfileUpdater.update(any(), any())).thenReturn(profileChanges);
        when(memoryUpdater.update(any(), any())).thenReturn(memorySummary);
        when(knowledgeGraphUpdater.update(any(), any())).thenReturn(graphChanges);
        when(behaviorTimelineUpdater.update(any(), any())).thenReturn(timelineEntry);
        when(featureStoreUpdater.update(any(), any(), any())).thenReturn(featureUpdate);

        AdaptationManager.AdaptationDecision decision = manager.process(context());

        assertThat(decision.profile()).isEqualTo(profile);
        assertThat(decision.profileChanges()).isEqualTo(profileChanges);
        assertThat(decision.memorySummary()).isEqualTo(memorySummary);
        assertThat(decision.graphChanges()).isEqualTo(graphChanges);
        assertThat(decision.timelineEntry()).isEqualTo(timelineEntry);
        assertThat(decision.featureUpdate()).isEqualTo(featureUpdate);
        assertThat(decision.summary().headline()).contains("proficient session");
    }
}
