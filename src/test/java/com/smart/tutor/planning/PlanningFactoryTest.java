package com.smart.tutor.planning;

import com.smart.tutor.strategy.StrategyType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link PlanningFactory}.
 *
 * <p>Verifies the assembled {@link PlanningBlueprint} carries the practice/assessment/revision
 * positions derived from the sequence, that an unreliable upstream strategy surfaces a warning
 * finding and caps confidence accordingly, and that alternatives are reflected in both the
 * explanation and the teacher summary.
 */
class PlanningFactoryTest {

    private final PlanningFactory factory = new PlanningFactory();

    private PlanningContext context(boolean reliable, List<StrategyType> alternatives) {
        return new PlanningContext(
                "strategy-1", 10L, 20L, "diag-1", StrategyType.VISUAL_LEARNING,
                reliable ? 0.9 : 0.3, reliable, 0.8, "Best fit", alternatives, LocalDateTime.now());
    }

    private PlanningProfile profile() {
        return new PlanningProfile(
                StrategyType.VISUAL_LEARNING, PlanningProfile.TeachingStyle.VISUAL,
                PlanningProfile.DifficultyProgression.GENTLE, PlanningProfile.ExplanationStyle.ANIMATED,
                PlanningProfile.ExampleStyle.SIMPLE,
                List.of(PlanningStep.StageType.INTRODUCTION, PlanningStep.StageType.PRACTICE, PlanningStep.StageType.ASSESSMENT));
    }

    private PlanningSequence sequence() {
        return new PlanningSequence(List.of(
                new PlanningStep(1, PlanningStep.StageType.INTRODUCTION, "Introduce Concept", "desc"),
                new PlanningStep(2, PlanningStep.StageType.PRACTICE, "Practice", "desc"),
                new PlanningStep(3, PlanningStep.StageType.ASSESSMENT, "Assessment", "desc")));
    }

    @Test
    void buildDerivesStagePositionsFromSequence() {
        PlanningBlueprint blueprint = factory.build(context(true, List.of()), profile(), sequence());

        assertThat(blueprint.practicePosition()).isEqualTo(2);
        assertThat(blueprint.assessmentPosition()).isEqualTo(3);
        assertThat(blueprint.revisionPosition()).isNull();
        assertThat(blueprint.blueprintId()).startsWith("plan-");
        assertThat(blueprint.studentId()).isEqualTo(10L);
        assertThat(blueprint.sessionId()).isEqualTo(20L);
    }

    @Test
    void unreliableStrategyProducesWarningFindingAndLowerConfidence() {
        PlanningBlueprint reliableBlueprint = factory.build(context(true, List.of()), profile(), sequence());
        PlanningBlueprint unreliableBlueprint = factory.build(context(false, List.of()), profile(), sequence());

        assertThat(unreliableBlueprint.explanation().warningCount()).isGreaterThan(0);
        assertThat(unreliableBlueprint.confidence().overall())
                .isLessThan(reliableBlueprint.confidence().overall());
    }

    @Test
    void alternativesAreReflectedInExplanationAndSummary() {
        PlanningBlueprint blueprint = factory.build(
                context(true, List.of(StrategyType.CODE_FIRST)), profile(), sequence());

        assertThat(blueprint.explanation().findings())
                .anyMatch(reason -> reason.code().equals("PLAN_ALTERNATIVES_AVAILABLE"));
        assertThat(blueprint.teacherSummary().highlights())
                .anyMatch(highlight -> highlight.contains("Alternative strategies"));
    }

    @Test
    void teacherSummaryHeadlineMentionsStudentIdAndStageCount() {
        PlanningBlueprint blueprint = factory.build(context(true, List.of()), profile(), sequence());

        assertThat(blueprint.teacherSummary().headline())
                .contains("10")
                .contains("3 stages");
    }

    @Test
    void confidenceIsClampedBetweenZeroAndOne() {
        PlanningBlueprint blueprint = factory.build(context(true, List.of()), profile(), sequence());

        assertThat(blueprint.confidence().overall()).isBetween(0.0, 1.0);
        assertThat(blueprint.confidence().sequenceCompleteness()).isBetween(0.0, 1.0);
    }
}
