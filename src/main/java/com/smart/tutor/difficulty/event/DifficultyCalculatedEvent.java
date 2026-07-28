package com.smart.tutor.difficulty.event;

public record DifficultyCalculatedEvent(String difficultyId, Long studentId, String recommendedDifficulty) {
}
