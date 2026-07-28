package com.smart.tutor.planning;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link PlanningSequence}.
 *
 * <p>Verifies {@link PlanningSequence#positionOf} returns the correct 1-based position (or
 * empty when a stage is absent), that {@link PlanningSequence#size()} matches the step count,
 * and that the constructor defensively copies its input list.
 */
class PlanningSequenceTest {

    private PlanningStep step(int order, PlanningStep.StageType stage) {
        return new PlanningStep(order, stage, "Label", "Description");
    }

    @Test
    void positionOfReturnsOneBasedIndexOfFirstMatch() {
        PlanningSequence sequence = new PlanningSequence(List.of(
                step(1, PlanningStep.StageType.INTRODUCTION),
                step(2, PlanningStep.StageType.PRACTICE),
                step(3, PlanningStep.StageType.ASSESSMENT)));

        assertThat(sequence.positionOf(PlanningStep.StageType.PRACTICE)).contains(2);
        assertThat(sequence.positionOf(PlanningStep.StageType.ASSESSMENT)).contains(3);
    }

    @Test
    void positionOfReturnsEmptyWhenStageAbsent() {
        PlanningSequence sequence = new PlanningSequence(List.of(step(1, PlanningStep.StageType.INTRODUCTION)));

        assertThat(sequence.positionOf(PlanningStep.StageType.REVISION)).isEmpty();
    }

    @Test
    void sizeMatchesStepCount() {
        PlanningSequence sequence = new PlanningSequence(List.of(
                step(1, PlanningStep.StageType.INTRODUCTION),
                step(2, PlanningStep.StageType.PRACTICE)));

        assertThat(sequence.size()).isEqualTo(2);
    }

    @Test
    void nullStepsBecomeEmptyList() {
        PlanningSequence sequence = new PlanningSequence(null);

        assertThat(sequence.size()).isZero();
        assertThat(sequence.steps()).isEmpty();
    }

    @Test
    void constructorDefensivelyCopiesInputList() {
        List<PlanningStep> mutable = new ArrayList<>();
        mutable.add(step(1, PlanningStep.StageType.INTRODUCTION));

        PlanningSequence sequence = new PlanningSequence(mutable);
        mutable.add(step(2, PlanningStep.StageType.PRACTICE));

        assertThat(sequence.size()).isEqualTo(1);
    }
}
