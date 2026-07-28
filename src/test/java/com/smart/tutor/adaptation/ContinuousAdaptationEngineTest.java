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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContinuousAdaptationEngineTest {

    @Mock
    private AdaptationManager adaptationManager;

    private ContinuousAdaptationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new ContinuousAdaptationEngine(adaptationManager);
    }

    private AdaptationContext context() {
        InteractionScore mid = InteractionScore.of(0.6);
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of(), List.of(),
                10, 5, 0.5, 6, 4, 3, TutorStatus.RUNNING, 15L);
    }

    private AdaptationManager.AdaptationDecision decision() {
        AdaptationProfile profile = new AdaptationProfile(0.8, 0.8, 0.8, 0.8, 0.8, AdaptationState.PROFICIENT,
                List.of(), List.of(), List.of());
        LearningProfileUpdater.ProfileChanges profileChanges = new LearningProfileUpdater.ProfileChanges(
                10L, "DEEP_LEARNER", 0.5, 0.6, 0.5, 0.6, List.of(), List.of());
        MemoryUpdater.MemorySummary memorySummary = new MemoryUpdater.MemorySummary(10L, "tutor-1",
                AdaptationState.PROFICIENT, 0.8, List.of(), List.of(), 6, 4);
        KnowledgeGraphUpdater.GraphChanges graphChanges = new KnowledgeGraphUpdater.GraphChanges(10L,
                List.of(), List.of(), 0);
        BehaviorTimelineUpdater.TimelineEntry timelineEntry = new BehaviorTimelineUpdater.TimelineEntry(99L, 10L,
                "tutor-1", AdaptationState.PROFICIENT, 0.8, LocalDateTime.now());
        FeatureStoreUpdater.FeatureUpdate featureUpdate = new FeatureStoreUpdater.FeatureUpdate(10L, 5L,
                List.of(), 1.0);
        AdaptationSummary summary = AdaptationSummary.of("headline", List.of());
        return new AdaptationManager.AdaptationDecision(profile, profileChanges, memorySummary, graphChanges,
                timelineEntry, featureUpdate, summary);
    }

    @Test
    void adaptDelegatesToAdaptationManagerAndReturnsOutcome() {
        AdaptationManager.AdaptationDecision decision = decision();
        when(adaptationManager.process(any(AdaptationContext.class))).thenReturn(decision);

        ContinuousAdaptationEngine.Outcome outcome = engine.adapt(context());

        assertThat(outcome.profile()).isEqualTo(decision.profile());
        assertThat(outcome.profileChanges()).isEqualTo(decision.profileChanges());
        assertThat(outcome.memorySummary()).isEqualTo(decision.memorySummary());
        assertThat(outcome.graphChanges()).isEqualTo(decision.graphChanges());
        assertThat(outcome.timelineEntry()).isEqualTo(decision.timelineEntry());
        assertThat(outcome.featureUpdate()).isEqualTo(decision.featureUpdate());
        assertThat(outcome.summary()).isEqualTo(decision.summary());
    }

    @Test
    void adaptRejectsNullContext() {
        assertThatThrownBy(() -> engine.adapt(null)).isInstanceOf(NullPointerException.class);
    }
}
