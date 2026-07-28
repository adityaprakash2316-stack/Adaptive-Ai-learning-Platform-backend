package com.smart.tutor.interaction;

import com.smart.tutor.lesson.LessonContent;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Student Response (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Chapter brief CREATE PACKAGE item 23, and the one input the brief's INPUT section names that
 * has no equivalent in any earlier chapter -- the full envelope one student submission arrives
 * in: which {@link #tutorSessionId()} it belongs to, which {@link #currentExecutionStep()} and
 * {@link #currentLessonType()} it is answering (echoed back from the most recent {@code
 * LessonContent} the student was shown -- see note below), the {@link StudentAnswer} itself,
 * {@link #responseTimeMillis()} (elapsed time between the lesson being shown and this response
 * arriving), {@link #attemptNumber()} (1 for a first try, incremented by the caller on retries),
 * and an optional {@link #expectedAnswer()} to grade against.
 *
 * <p><b>Why {@code currentExecutionStep}/{@code currentLessonType} are echoed here rather than
 * re-fetched:</b> per the chapter brief's INPUT section this package may receive a {@code
 * LessonContent} but must never call back into the Lesson Delivery Engine or Conversation Engine
 * to look one up -- {@code LessonDeliveryService} and {@code ConversationService} (Chapters 10C
 * and 10B, both locked, "Never rewrite completed modules") expose no read-only "what was the last
 * thing shown" query, only stateful {@code render}/{@code next} and {@code send}/{@code reply}
 * calls that would themselves advance those chapters' own state as a side effect of answering a
 * question this chapter has no business asking. Carrying the two values directly on {@code
 * StudentResponse} keeps this chapter's own {@link InteractionContext#from} a pure function of
 * data already in hand, with no hidden calls into the two locked chapters above it.
 *
 * <p>Immutable, like every domain record in this package. {@link #of} stamps {@link
 * #submittedAt()} at construction time, mirroring {@code TutorSession.create}'s own
 * construction-time timestamp convention from Chapter 10A.
 */
public record StudentResponse(
        String tutorSessionId,
        int currentExecutionStep,
        LessonContent.LessonType currentLessonType,
        StudentAnswer answer,
        long responseTimeMillis,
        int attemptNumber,
        String expectedAnswer,
        LocalDateTime submittedAt) {

    public StudentResponse {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
        Objects.requireNonNull(answer, "answer");
        Objects.requireNonNull(submittedAt, "submittedAt");
        if (currentExecutionStep < 0) {
            throw new IllegalArgumentException("currentExecutionStep must be >= 0, got " + currentExecutionStep);
        }
        if (responseTimeMillis < 0) {
            throw new IllegalArgumentException("responseTimeMillis must be >= 0, got " + responseTimeMillis);
        }
        if (attemptNumber < 1) {
            throw new IllegalArgumentException("attemptNumber must be >= 1, got " + attemptNumber);
        }
    }

    /** Stamps {@link #submittedAt()} at construction time -- the call site {@code
     * InteractionMapper} (request DTO -> domain) and this batch's tests use to build a {@code
     * StudentResponse}. */
    public static StudentResponse of(String tutorSessionId, int currentExecutionStep,
                                      LessonContent.LessonType currentLessonType, StudentAnswer answer,
                                      long responseTimeMillis, int attemptNumber, String expectedAnswer) {
        return new StudentResponse(tutorSessionId, currentExecutionStep, currentLessonType, answer,
                responseTimeMillis, attemptNumber, expectedAnswer, LocalDateTime.now());
    }
}
