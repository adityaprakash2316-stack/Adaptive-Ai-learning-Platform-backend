package com.smart.tutor.interaction.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.Objects;

/**
 * Interaction Respond Request (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/interaction/respond} -- the student submits a
 * fresh response to whichever step they are currently on. {@code InteractionController} resolves
 * {@link #tutorSessionId()} to an actual {@code TutorSession} via {@code
 * TutorSessionService#current} (mirroring every other controller in this codebase), then builds
 * the domain-level {@code StudentAnswer}/{@code StudentResponse} pair from the remaining fields
 * here and calls {@code InteractionContext#from(TutorSession, StudentResponse,
 * InteractionState)}.
 *
 * <p>{@link #currentExecutionStep()} and {@link #currentLessonType()} are required on the wire
 * rather than re-derived server-side, echoing the same design constraint documented on {@code
 * StudentResponse}: this package cannot read "the last thing shown" back out of the locked Lesson
 * Delivery or Conversation Engines without triggering one of their own stateful actions as a side
 * effect, so the caller -- which already received that {@code LessonContent} from {@code POST
 * /api/v1/lesson/render} or {@code /next} -- echoes the two fields it needs graded against back
 * on this request.
 *
 * <p>{@link #responseText()} is required but may be blank when {@link #skipped()} is {@code
 * true}; {@code InteractionController} is responsible for enforcing that pairing when it builds
 * the domain {@code StudentAnswer} (via {@code StudentAnswer#skipped()} when {@code skipped} is
 * {@code true}, {@code StudentAnswer#of} otherwise), mirroring {@link StudentAnswer}'s own
 * constructor invariant.
 */
public record InteractionRespondRequest(
        @NotBlank String tutorSessionId,
        @PositiveOrZero int currentExecutionStep,
        @NotBlank String currentLessonType,
        String responseText,
        boolean skipped,
        @PositiveOrZero long responseTimeMillis,
        @NotNull @Min(1) Integer attemptNumber,
        String expectedAnswer,
        Double selfReportedConfidence) {

    public InteractionRespondRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(currentLessonType, "currentLessonType");
        responseText = responseText == null ? "" : responseText;
    }
}
