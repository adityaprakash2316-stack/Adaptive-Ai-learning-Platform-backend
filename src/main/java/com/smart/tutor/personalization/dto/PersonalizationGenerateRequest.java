package com.smart.tutor.personalization.dto;

import jakarta.validation.constraints.NotNull;

public record PersonalizationGenerateRequest(@NotNull Long studentId) {
}
