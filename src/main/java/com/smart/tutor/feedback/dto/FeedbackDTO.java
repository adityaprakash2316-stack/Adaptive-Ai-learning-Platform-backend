package com.smart.tutor.feedback.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Feedback DTO (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Wire shape for a {@code FeedbackResult}, produced by {@code FeedbackMapper#toDto} and
 * returned from {@code POST /api/v1/feedback/generate} (brief's GENERATE APIs section).
 * Field-for-field the same shape as {@code FeedbackResult}, flattened -- {@code feedbackType},
 * {@code nextRecommendationPriority}, and {@code reflectionState} are serialized as plain
 * strings rather than the domain enum/record types, the same way {@code InteractionDTO} avoids
 * leaking {@code InteractionEvaluation.CorrectnessLevel} onto the wire in Chapter 10D.
 *
 * <p>Placed in {@code com.smart.tutor.feedback.dto} rather than the flat {@code feedback/} layout
 * the chapter brief's CREATE PACKAGE section lists for {@code FeedbackDTO.java} -- mirroring
 * {@code InteractionDTO}'s placement in {@code com.smart.tutor.interaction.dto} from Chapter 10D,
 * the same documented deviation this chapter's own {@code FeedbackHistory}/{@code FeedbackAudit}
 * placement in {@code com.smart.tutor.model} already makes.
 */
public record FeedbackDTO(
        String feedbackId,
        Long studentId,
        Long sessionId,
        String feedbackMessage,
        String feedbackType,
        String reflectionHeadline,
        List<String> reflectionHighlights,
        String motivationMessage,
        List<String> strengths,
        List<String> improvementAreas,
        String nextRecommendation,
        String nextRecommendationPriority,
        String sessionSummary,
        double feedbackConfidenceOverall,
        boolean feedbackConfidenceReliable,
        LocalDateTime timestamp) {

    public FeedbackDTO {
        Objects.requireNonNull(feedbackId, "feedbackId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(feedbackMessage, "feedbackMessage");
        Objects.requireNonNull(feedbackType, "feedbackType");
        Objects.requireNonNull(reflectionHeadline, "reflectionHeadline");
        Objects.requireNonNull(motivationMessage, "motivationMessage");
        Objects.requireNonNull(nextRecommendation, "nextRecommendation");
        Objects.requireNonNull(sessionSummary, "sessionSummary");
        Objects.requireNonNull(timestamp, "timestamp");
        reflectionHighlights = reflectionHighlights == null ? List.of() : List.copyOf(reflectionHighlights);
        strengths = strengths == null ? List.of() : List.copyOf(strengths);
        improvementAreas = improvementAreas == null ? List.of() : List.copyOf(improvementAreas);
    }
}
