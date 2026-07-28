package com.smart.tutor.lesson.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Lesson DTO (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Wire shape for a {@code LessonContent}, produced by {@code LessonMapper#toDto} and returned
 * from {@code POST /api/v1/lesson/render} and {@code POST /api/v1/lesson/next} (brief's GENERATE
 * APIs section). Field-for-field the same shape as {@code LessonContent} plus its nested {@code
 * LessonModule}, flattened -- {@code currentLesson} is serialized as its enum {@code name()}
 * rather than the domain enum type, the same way {@code ConversationDTO} avoids leaking {@code
 * ConversationResponse.ConversationMessageType} onto the wire in Chapter 10B. Placed in {@code
 * com.smart.tutor.lesson.dto}, mirroring {@code ConversationDTO}'s own placement in {@code
 * com.smart.tutor.conversation.dto}.
 */
public record LessonDTO(
        String lessonId,
        Long studentId,
        Long sessionId,
        String currentLesson,
        int currentExecutionStep,
        String objective,
        String explanation,
        List<String> examples,
        List<String> visualAssets,
        List<String> codeSnippets,
        String practiceInstructions,
        int estimatedDurationMinutes,
        String difficultyLevel,
        String expectedOutcome,
        LocalDateTime timestamp) {

    public LessonDTO {
        Objects.requireNonNull(lessonId, "lessonId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(currentLesson, "currentLesson");
        Objects.requireNonNull(objective, "objective");
        Objects.requireNonNull(explanation, "explanation");
        Objects.requireNonNull(practiceInstructions, "practiceInstructions");
        Objects.requireNonNull(expectedOutcome, "expectedOutcome");
        examples = examples == null ? List.of() : List.copyOf(examples);
        visualAssets = visualAssets == null ? List.of() : List.copyOf(visualAssets);
        codeSnippets = codeSnippets == null ? List.of() : List.copyOf(codeSnippets);
    }
}
