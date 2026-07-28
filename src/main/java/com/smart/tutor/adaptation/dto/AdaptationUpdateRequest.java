package com.smart.tutor.adaptation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdaptationUpdateRequest(
        @NotBlank String tutorSessionId,
        @NotNull Long studentId,
        Long sessionId,
        @NotBlank String interactionId,
        @NotNull Double accuracy,
        @NotNull Double engagement,
        @NotNull Double confidenceValue,
        @NotBlank String confidenceSource,
        @NotBlank String correctness,
        @NotBlank String feedbackId,
        @NotNull Double feedbackConfidenceOverall,
        @NotNull Double feedbackConfidenceDataCompleteness,
        @NotNull Double feedbackConfidenceSignalAgreement,
        java.util.List<String> feedbackStrengths,
        java.util.List<String> feedbackImprovementAreas,
        @NotNull Integer totalSteps,
        @NotNull Integer completedSteps,
        @NotNull Double completionFraction,
        @NotNull Integer conversationTurnCount,
        @NotNull Integer lessonDeliveryCount,
        @NotNull Integer responsesRecorded,
        @NotBlank String tutorStatus,
        @NotNull Long sessionDurationMinutes) {
}
