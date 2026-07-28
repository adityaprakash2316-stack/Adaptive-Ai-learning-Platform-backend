package com.smart.tutor.analytics.dto;

import jakarta.validation.constraints.NotNull;

public record AnalyticsGenerateRequest(@NotNull Long studentId) {
}
