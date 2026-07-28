package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.decisioncontext.DecisionReason;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptationFactoryTest {

    private final AdaptationFactory factory = new AdaptationFactory();

    private AdaptationContext context(int responsesRecorded) {
        InteractionScore mid = InteractionScore.of(0.6);
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", mid, mid,
                InteractionConfidence.inferred(0.6), InteractionEvaluation.CorrectnessLevel.CORRECT,
                "feedback-1", new FeedbackConfidence(0.8, 1.0, 1.0), List.of("strength"), List.of("weakness"),
                10, 5, 0.5, 6, 4, responsesRecorded, TutorStatus.RUNNING, 15L);
    }

    private ContinuousAdaptationEngine.Outcome outcome(AdaptationProfile profile) {
        LearningProfileUpdater.ProfileChanges profileChanges = new LearningProfileUpdater.ProfileChanges(
                10L, "DEEP_LEARNER", 0.5, 0.6, 0.5, 0.6, List.of("strength"), List.of("weakness"));
        MemoryUpdater.MemorySummary memorySummary = new MemoryUpdater.MemorySummary(10L, "tutor-1",
                profile.state(), profile.overallSessionPerformance(), List.of("strength"), List.of("weakness"), 6, 4);
        KnowledgeGraphUpdater.GraphChanges graphChanges = new KnowledgeGraphUpdater.GraphChanges(10L,
                List.of("strength"), List.of("weakness"), 2);
        BehaviorTimelineUpdater.TimelineEntry timelineEntry = new BehaviorTimelineUpdater.TimelineEntry(99L, 10L,
                "tutor-1", profile.state(), profile.overallSessionPerformance(), LocalDateTime.now());
        FeatureStoreUpdater.FeatureUpdate featureUpdate = new FeatureStoreUpdater.FeatureUpdate(10L, 5L,
                List.of("overallSessionPerformance"), 1.0);
        AdaptationSummary summary = AdaptationSummary.of("headline", List.of());
        return new ContinuousAdaptationEngine.Outcome(profile, profileChanges, memorySummary, graphChanges,
                timelineEntry, featureUpdate, summary);
    }

    private AdaptationProfile profile(double accuracy, double engagement, double confidence) {
        return new AdaptationProfile(0.7, accuracy, engagement, confidence, 0.7, AdaptationState.PROFICIENT,
                List.of("strength"), List.of("weakness"), List.of());
    }

    @Test
    void buildAssemblesAdaptationResultFromContextAndOutcome() {
        ContinuousAdaptationEngine.Outcome outcome = outcome(profile(0.7, 0.7, 0.7));

        AdaptationResult result = factory.build(context(3), outcome);

        assertThat(result.adaptationId()).isEqualTo("adaptation-tutor-1");
        assertThat(result.studentId()).isEqualTo(10L);
        assertThat(result.tutorSessionId()).isEqualTo("tutor-1");
        assertThat(result.updatedLearningProfile()).isEqualTo(outcome.profileChanges());
        assertThat(result.updatedMemorySummary()).isEqualTo(outcome.memorySummary());
        assertThat(result.knowledgeGraphChanges()).isEqualTo(outcome.graphChanges());
        assertThat(result.behaviorUpdates()).isEqualTo(outcome.timelineEntry());
        assertThat(result.featureUpdates()).isEqualTo(outcome.featureUpdate());
        assertThat(result.adaptationSummary()).isEqualTo(outcome.summary());
    }

    @Test
    void buildExplanationAlwaysIncludesAppliedFinding() {
        AdaptationExplanation explanation = factory.buildExplanation(context(3), outcome(profile(0.7, 0.7, 0.7)));

        assertThat(explanation.findings()).extracting(DecisionReason::code).contains("ADAPTATION_APPLIED");
    }

    @Test
    void buildExplanationFlagsLowDataCompletenessWhenFewResponsesRecorded() {
        AdaptationExplanation explanation = factory.buildExplanation(context(1), outcome(profile(0.7, 0.7, 0.7)));

        assertThat(explanation.findings()).extracting(DecisionReason::code)
                .contains("ADAPTATION_LOW_DATA_COMPLETENESS");
    }

    @Test
    void buildExplanationFlagsSignalDisagreementWhenSignalsSpreadWidely() {
        AdaptationExplanation explanation = factory.buildExplanation(context(3), outcome(profile(0.1, 0.9, 0.5)));

        assertThat(explanation.findings()).extracting(DecisionReason::code)
                .contains("ADAPTATION_SIGNAL_DISAGREEMENT");
    }

    @Test
    void buildExplanationOmitsWarningsWhenDataIsCompleteAndSignalsAgree() {
        AdaptationExplanation explanation = factory.buildExplanation(context(3), outcome(profile(0.7, 0.72, 0.68)));

        assertThat(explanation.warningCount()).isZero();
    }
}
