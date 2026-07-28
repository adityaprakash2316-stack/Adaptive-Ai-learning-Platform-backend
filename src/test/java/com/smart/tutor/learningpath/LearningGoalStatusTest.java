package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LearningGoalStatusTest {

    @Test
    void hasExactlySixStatusesInOrder() {
        assertThat(LearningGoalStatus.values()).containsExactly(LearningGoalStatus.NOT_STARTED,
                LearningGoalStatus.IN_PROGRESS, LearningGoalStatus.ON_TRACK, LearningGoalStatus.AT_RISK,
                LearningGoalStatus.COMPLETED, LearningGoalStatus.REVISED);
    }

    @Test
    void valueOfResolvesEachConstant() {
        assertThat(LearningGoalStatus.valueOf("NOT_STARTED")).isEqualTo(LearningGoalStatus.NOT_STARTED);
        assertThat(LearningGoalStatus.valueOf("IN_PROGRESS")).isEqualTo(LearningGoalStatus.IN_PROGRESS);
        assertThat(LearningGoalStatus.valueOf("ON_TRACK")).isEqualTo(LearningGoalStatus.ON_TRACK);
        assertThat(LearningGoalStatus.valueOf("AT_RISK")).isEqualTo(LearningGoalStatus.AT_RISK);
        assertThat(LearningGoalStatus.valueOf("COMPLETED")).isEqualTo(LearningGoalStatus.COMPLETED);
        assertThat(LearningGoalStatus.valueOf("REVISED")).isEqualTo(LearningGoalStatus.REVISED);
    }
}
