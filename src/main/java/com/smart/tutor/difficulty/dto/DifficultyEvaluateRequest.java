package com.smart.tutor.difficulty.dto;

import jakarta.validation.constraints.NotNull;

public record DifficultyEvaluateRequest(@NotNull Long studentId) {
}
