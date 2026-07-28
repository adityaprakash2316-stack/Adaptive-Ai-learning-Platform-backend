package com.smart.tutor.difficulty.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyCompletedEventTest {

    @Test
    void holdsDifficultyIdAndStudentId() {
        DifficultyCompletedEvent event = new DifficultyCompletedEvent("difficulty-1", 7L);

        assertThat(event.difficultyId()).isEqualTo("difficulty-1");
        assertThat(event.studentId()).isEqualTo(7L);
    }
}
