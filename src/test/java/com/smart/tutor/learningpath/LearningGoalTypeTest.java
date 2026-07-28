package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LearningGoalTypeTest {

    @Test
    void hasExactlyFourTypesInOrder() {
        assertThat(LearningGoalType.values()).containsExactly(LearningGoalType.SHORT_TERM,
                LearningGoalType.WEEKLY, LearningGoalType.MONTHLY, LearningGoalType.LONG_TERM);
    }

    @Test
    void valueOfResolvesEachConstant() {
        assertThat(LearningGoalType.valueOf("SHORT_TERM")).isEqualTo(LearningGoalType.SHORT_TERM);
        assertThat(LearningGoalType.valueOf("WEEKLY")).isEqualTo(LearningGoalType.WEEKLY);
        assertThat(LearningGoalType.valueOf("MONTHLY")).isEqualTo(LearningGoalType.MONTHLY);
        assertThat(LearningGoalType.valueOf("LONG_TERM")).isEqualTo(LearningGoalType.LONG_TERM);
    }
}
