package com.smart.tutor.adaptation;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.feedback.FeedbackConfidence;
import com.smart.tutor.interaction.InteractionConfidence;
import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptationAnalyzerTest {

    private final AdaptationAnalyzer analyzer = new AdaptationAnalyzer();

    private AdaptationContext context(double accuracy, double engagement, double confidence,
                                       double completionFraction, List<String> strengths,
                                       List<String> improvementAreas) {
        return new AdaptationContext("tutor-1", 10L, 20L, "interaction-1", InteractionScore.of(accuracy),
                InteractionScore.of(engagement), InteractionConfidence.inferred(confidence),
                InteractionEvaluation.CorrectnessLevel.CORRECT, "feedback-1",
                new FeedbackConfidence(0.8, 1.0, 1.0), strengths, improvementAreas, 10, 5, completionFraction,
                6, 4, 3, TutorStatus.RUNNING, 15L);
    }

    @Test
    void classifiesLowSignalsAsStruggling() {
        AdaptationProfile profile = analyzer.analyze(context(0.1, 0.1, 0.1, 0.1, List.of(), List.of()));

        assertThat(profile.state()).isEqualTo(AdaptationState.STRUGGLING);
    }

    @Test
    void classifiesHighSignalsAsExcelling() {
        AdaptationProfile profile = analyzer.analyze(context(0.95, 0.95, 0.95, 0.95, List.of(), List.of()));

        assertThat(profile.state()).isEqualTo(AdaptationState.EXCELLING);
    }

    @Test
    void classifiesMidRangeSignalsAsProgressing() {
        AdaptationProfile profile = analyzer.analyze(context(0.6, 0.6, 0.6, 0.6, List.of(), List.of()));

        assertThat(profile.state()).isEqualTo(AdaptationState.PROGRESSING);
    }

    @Test
    void carriesFeedbackStrengthsAndImprovementAreasOntoProfile() {
        AdaptationProfile profile = analyzer.analyze(
                context(0.6, 0.6, 0.6, 0.6, List.of("Strong recall"), List.of("Base cases")));

        assertThat(profile.strengths()).containsExactly("Strong recall");
        assertThat(profile.improvementAreas()).containsExactly("Base cases");
    }

    @Test
    void addsHighPriorityRecommendationWhenStruggling() {
        AdaptationProfile profile = analyzer.analyze(context(0.1, 0.1, 0.1, 0.1, List.of(), List.of()));

        assertThat(profile.recommendations()).isNotEmpty();
        assertThat(profile.recommendations().get(0).priority()).isEqualTo(AdaptationRecommendation.Priority.HIGH);
    }

    @Test
    void addsExtraRecommendationWhenImprovementAreasPresent() {
        AdaptationProfile profile = analyzer.analyze(
                context(0.6, 0.6, 0.6, 0.6, List.of(), List.of("Base cases")));

        assertThat(profile.recommendations()).hasSizeGreaterThanOrEqualTo(2);
    }
}
