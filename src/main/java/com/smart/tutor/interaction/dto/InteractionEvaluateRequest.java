package com.smart.tutor.interaction.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.Objects;

/**
 * Interaction Evaluate Request (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/interaction/evaluate} -- field-for-field
 * identical to {@link InteractionRespondRequest}, kept as a distinct record rather than reused
 * directly so {@code InteractionController} can route the two brief-named endpoints
 * independently, mirroring {@code InteractionService#respond}/{@code #evaluate} themselves being
 * kept as two distinct methods over one shared {@code coordinate} pass (see {@code
 * InteractionService}'s own docs). Per the brief's GENERATE APIs section this endpoint
 * "re-evaluates" a response rather than recording a brand-new one, but since this chapter's
 * evaluation logic in {@link com.smart.tutor.interaction.InteractionAnalyzer} is a pure function
 * of its inputs, re-submitting the same fields here reproduces the same {@code InteractionResult}
 * exactly.
 */
public record InteractionEvaluateRequest(
        @NotBlank String tutorSessionId,
        @PositiveOrZero int currentExecutionStep,
        @NotBlank String currentLessonType,
        String responseText,
        boolean skipped,
        @PositiveOrZero long responseTimeMillis,
        @NotNull @Min(1) Integer attemptNumber,
        String expectedAnswer,
        Double selfReportedConfidence) {

    public InteractionEvaluateRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(currentLessonType, "currentLessonType");
        responseText = responseText == null ? "" : responseText;
    }
}
