package com.smart.tutor.feedback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.Objects;

/**
 * Feedback Generate Request (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/feedback/generate}. The chapter brief's
 * INPUT section names {@code TutorSession}, {@code InteractionResult}, {@code
 * ConversationContext}, and {@code LessonContent} as the four types {@code ReflectionContext#from}
 * assembles from -- but unlike {@code InteractionController}, this controller has no live
 * repository of already-computed {@code InteractionResult}/{@code ConversationContext} values to
 * resolve a bare ID against (neither type is durably stored anywhere queryable by this chapter's
 * INPUT boundary). This request therefore carries the already-evaluated structural fields those
 * four types would have supplied directly -- one field per {@link
 * com.smart.tutor.feedback.ReflectionContext} field -- mirroring {@code
 * InteractionEvaluateRequest}'s own documented choice to carry raw evaluation inputs rather than
 * re-fetch a domain object in Chapter 10D. {@code FeedbackController} builds a {@code
 * ReflectionContext} directly from these fields via its canonical constructor rather than {@code
 * ReflectionContext#from}, since no live {@code TutorSession}/{@code InteractionResult}/{@code
 * ConversationContext}/{@code LessonContent} quartet is available at this boundary. A caller that
 * already holds all four objects in-process may still prefer {@code ReflectionContext#from}
 * directly.
 */
public record FeedbackGenerateRequest(
        @NotBlank String tutorSessionId,
        @NotNull Long studentId,
        Long sessionId,
        @NotBlank String interactionId,
        @NotNull @jakarta.validation.constraints.DecimalMin("0.0") @jakarta.validation.constraints.DecimalMax("1.0")
        Double interactionScore,
        @NotNull @jakarta.validation.constraints.DecimalMin("0.0") @jakarta.validation.constraints.DecimalMax("1.0")
        Double accuracy,
        @NotNull @jakarta.validation.constraints.DecimalMin("0.0") @jakarta.validation.constraints.DecimalMax("1.0")
        Double confidenceValue,
        @NotBlank String confidenceSource,
        @NotNull @jakarta.validation.constraints.DecimalMin("0.0") @jakarta.validation.constraints.DecimalMax("1.0")
        Double engagement,
        @NotNull @jakarta.validation.constraints.DecimalMin("0.0") @jakarta.validation.constraints.DecimalMax("1.0")
        Double participation,
        @NotNull @jakarta.validation.constraints.DecimalMin("0.0") @jakarta.validation.constraints.DecimalMax("1.0")
        Double completionScore,
        @NotBlank String correctness,
        @NotBlank String summaryHeadline,
        String summaryKeyObservation,
        @PositiveOrZero int currentExecutionStep,
        @PositiveOrZero int totalSteps,
        String currentLessonType,
        String lessonId,
        @NotBlank String tutorStatus,
        boolean checkpoint,
        boolean blockingCheckpoint,
        @PositiveOrZero int responsesRecorded) {

    public FeedbackGenerateRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(interactionId, "interactionId");
        Objects.requireNonNull(correctness, "correctness");
        Objects.requireNonNull(summaryHeadline, "summaryHeadline");
        Objects.requireNonNull(tutorStatus, "tutorStatus");
    }
}
