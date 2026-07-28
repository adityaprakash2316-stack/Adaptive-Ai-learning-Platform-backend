package com.smart.tutor.learningpath.dto;

import jakarta.validation.constraints.NotNull;

public record LearningPathGenerateRequest(@NotNull Long studentId) {
}
