package com.smart.tutor.learningpath;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LearningGoalPriorityTest {

    @Test
    void hasExactlyFourPrioritiesInOrder() {
        assertThat(LearningGoalPriority.values()).containsExactly(LearningGoalPriority.LOW,
                LearningGoalPriority.MEDIUM, LearningGoalPriority.HIGH, LearningGoalPriority.CRITICAL);
    }

    @Test
    void valueOfResolvesEachConstant() {
        assertThat(LearningGoalPriority.valueOf("LOW")).isEqualTo(LearningGoalPriority.LOW);
        assertThat(LearningGoalPriority.valueOf("MEDIUM")).isEqualTo(LearningGoalPriority.MEDIUM);
        assertThat(LearningGoalPriority.valueOf("HIGH")).isEqualTo(LearningGoalPriority.HIGH);
        assertThat(LearningGoalPriority.valueOf("CRITICAL")).isEqualTo(LearningGoalPriority.CRITICAL);
    }
}
