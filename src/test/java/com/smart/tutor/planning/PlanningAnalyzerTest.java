package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link PlanningAnalyzer}.
 *
 * <p>Verifies the two worked examples from the brief's EXAMPLES section produce the exact stage
 * order given, that the revision extrapolation is sane, and that any unrecognized {@link
 * StrategyType} falls through to the default profile rather than throwing.
 */
class PlanningAnalyzerTest {

    private final PlanningAnalyzer analyzer = new PlanningAnalyzer();

    private PlanningContext contextFor(StrategyType strategy) {
        return new PlanningContext(
                "strategy-1", 1L, 1L, "diag-1", strategy, 0.8, true, 0.8, "reason", List.of(), LocalDateTime.now());
    }

    @Test
    void visualLearningMatchesBriefExample() {
        PlanningProfile profile = analyzer.analyze(contextFor(StrategyType.VISUAL_LEARNING));

        assertThat(profile.stageOrder()).containsExactly(
                PlanningStep.StageType.INTRODUCTION,
                PlanningStep.StageType.VISUAL_AID,
                PlanningStep.StageType.ANIMATED_EXPLANATION,
                PlanningStep.StageType.EXAMPLE,
                PlanningStep.StageType.PRACTICE,
                PlanningStep.StageType.ASSESSMENT);
        assertThat(profile.teachingStyle()).isEqualTo(PlanningProfile.TeachingStyle.VISUAL);
        assertThat(profile.explanationStyle()).isEqualTo(PlanningProfile.ExplanationStyle.ANIMATED);
    }

    @Test
    void codeFirstMatchesBriefExample() {
        PlanningProfile profile = analyzer.analyze(contextFor(StrategyType.CODE_FIRST));

        assertThat(profile.stageOrder()).containsExactly(
                PlanningStep.StageType.PROBLEM_STATEMENT,
                PlanningStep.StageType.CODE_WALKTHROUGH,
                PlanningStep.StageType.DEBUGGING_EXERCISE,
                PlanningStep.StageType.PRACTICE,
                PlanningStep.StageType.ASSESSMENT);
        assertThat(profile.teachingStyle()).isEqualTo(PlanningProfile.TeachingStyle.CODE_FIRST);
        assertThat(profile.exampleStyle()).isEqualTo(PlanningProfile.ExampleStyle.CODE_BASED);
    }

    @Test
    void revisionProfileIncludesRevisionAndFeedbackStages() {
        PlanningProfile profile = analyzer.analyze(contextFor(StrategyType.REVISION));

        assertThat(profile.stageOrder()).contains(
                PlanningStep.StageType.REVISION,
                PlanningStep.StageType.FEEDBACK,
                PlanningStep.StageType.ASSESSMENT,
                PlanningStep.StageType.REVIEW);
        assertThat(profile.teachingStyle()).isEqualTo(PlanningProfile.TeachingStyle.REVISION_FOCUSED);
    }

    /**
     * Every {@link StrategyType} constant -- the three the analyzer recognizes by name plus
     * whatever else exists in the enum -- must produce a non-empty, self-consistent profile
     * that always covers practice and assessment. Deliberately avoids naming any {@code
     * StrategyType} constant beyond {@code VISUAL_LEARNING}, {@code CODE_FIRST}, and {@code
     * REVISION} (the three {@link PlanningAnalyzer}'s own switch already names), since this
     * test batch has no source visibility into the full {@code StrategyType} enum.
     */
    @Test
    void everyStrategyTypeProducesANonEmptyProfile() {
        for (StrategyType strategy : StrategyType.values()) {
            PlanningProfile profile = analyzer.analyze(contextFor(strategy));
            assertThat(profile.stageOrder()).isNotEmpty();
            assertThat(profile.strategy()).isEqualTo(strategy);
            assertThat(profile.stageOrder()).contains(PlanningStep.StageType.PRACTICE, PlanningStep.StageType.ASSESSMENT);
        }
    }
}
