package com.smart.tutor.difficulty.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyStoredEventTest {

    @Test
    void holdsDifficultyIdAndStudentId() {
        DifficultyStoredEvent event = new DifficultyStoredEvent("difficulty-1", 7L);

        assertThat(event.difficultyId()).isEqualTo("difficulty-1");
        assertThat(event.studentId()).isEqualTo(7L);
    }
}
