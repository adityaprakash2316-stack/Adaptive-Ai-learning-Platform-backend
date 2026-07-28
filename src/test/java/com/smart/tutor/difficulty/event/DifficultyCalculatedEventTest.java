package com.smart.tutor.difficulty.event;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DifficultyCalculatedEventTest {

    @Test
    void holdsDifficultyIdStudentIdAndRecommendedDifficulty() {
        DifficultyCalculatedEvent event = new DifficultyCalculatedEvent("difficulty-1", 7L, "MODERATE");

        assertThat(event.difficultyId()).isEqualTo("difficulty-1");
        assertThat(event.studentId()).isEqualTo(7L);
        assertThat(event.recommendedDifficulty()).isEqualTo("MODERATE");
    }
}
