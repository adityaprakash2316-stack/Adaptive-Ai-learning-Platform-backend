package com.smart.tutor.reflection.dto;

import jakarta.validation.constraints.NotNull;

public record ReflectionRequest(@NotNull Long studentId) {
}
