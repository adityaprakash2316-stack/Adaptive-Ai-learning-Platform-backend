package com.smart.tutor.knowledgegap.dto;

import jakarta.validation.constraints.NotNull;

public record KnowledgeGapDetectRequest(@NotNull Long studentId) {
}
