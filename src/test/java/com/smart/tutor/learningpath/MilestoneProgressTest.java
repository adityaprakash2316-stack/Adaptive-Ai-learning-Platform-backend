package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MilestoneProgressTest {

    @Test
    void ofHoldsProvidedValues() {
        MilestoneProgress progress = MilestoneProgress.of("milestone-1", 60.0, false);

        assertThat(progress.milestoneId()).isEqualTo("milestone-1");
        assertThat(progress.percentComplete()).isEqualTo(60.0);
        assertThat(progress.achieved()).isFalse();
    }

    @Test
    void constructorClampsPercentCompleteToValidRange() {
        MilestoneProgress progress = MilestoneProgress.of("milestone-2", 150.0, true);

        assertThat(progress.percentComplete()).isEqualTo(100.0);

        MilestoneProgress negative = MilestoneProgress.of("milestone-3", -10.0, false);

        assertThat(negative.percentComplete()).isEqualTo(0.0);
    }

    @Test
    void constructorRejectsNullMilestoneId() {
        assertThatThrownBy(() -> MilestoneProgress.of(null, 50.0, false))
                .isInstanceOf(NullPointerException.class);
    }
}
