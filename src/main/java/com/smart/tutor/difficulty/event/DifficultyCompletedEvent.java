package com.smart.tutor.difficulty.event;

public record DifficultyCompletedEvent(String difficultyId, Long studentId) {
}
