package com.smart.tutor.interaction.dto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Interaction DTO (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Wire shape for an {@code InteractionResult}, produced by {@code InteractionMapper#toDto} and
 * returned from {@code POST /api/v1/interaction/respond} and {@code POST
 * /api/v1/interaction/evaluate} (brief's GENERATE APIs section). Field-for-field the same shape
 * as {@code InteractionResult}, flattened -- {@code correctness}, {@code confidenceLevel}, and
 * every {@code *ScoreBand} are serialized as plain strings rather than the domain enum/record
 * types, the same way {@code ConversationDTO} avoids leaking {@code
 * ConversationState.ConversationPhase} onto the wire in Chapter 10B and {@code LessonDTO} avoids
 * leaking {@code LessonContent.LessonType} in Chapter 10C.
 *
 * <p>Placed in {@code com.smart.tutor.interaction.dto} rather than the flat {@code interaction/}
 * layout the chapter brief's CREATE PACKAGE section lists for {@code InteractionDTO.java} --
 * mirroring {@code ConversationDTO}'s placement in {@code com.smart.tutor.conversation.dto} and
 * {@code LessonDTO}'s in {@code com.smart.tutor.lesson.dto}, the same documented deviation this
 * chapter's first batch already made for {@code InteractionHistory}/{@code InteractionAudit}
 * landing in {@code com.smart.tutor.model}.
 */
public record InteractionDTO(
        String interactionId,
        Long studentId,
        Long sessionId,
        double interactionScore,
        String interactionScoreBand,
        double accuracyScore,
        double confidenceScore,
        String confidenceLevel,
        double engagementScore,
        double participationScore,
        double completionScore,
        String correctness,
        int currentStep,
        String currentLesson,
        String summaryHeadline,
        String summaryKeyObservation,
        LocalDateTime timestamp) {

    public InteractionDTO {
        Objects.requireNonNull(interactionId, "interactionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(interactionScoreBand, "interactionScoreBand");
        Objects.requireNonNull(confidenceLevel, "confidenceLevel");
        Objects.requireNonNull(correctness, "correctness");
        Objects.requireNonNull(summaryHeadline, "summaryHeadline");
        Objects.requireNonNull(timestamp, "timestamp");
    }
}
