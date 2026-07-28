package com.smart.tutor.difficulty.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyEvaluationStartedEventTest {

    @Test
    void holdsStudentId() {
        DifficultyEvaluationStartedEvent event = new DifficultyEvaluationStartedEvent(7L);

        assertThat(event.studentId()).isEqualTo(7L);
    }

    @Test
    void equalEventsAreEqualAndHaveSameHashCode() {
        DifficultyEvaluationStartedEvent a = new DifficultyEvaluationStartedEvent(7L);
        DifficultyEvaluationStartedEvent b = new DifficultyEvaluationStartedEvent(7L);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}
