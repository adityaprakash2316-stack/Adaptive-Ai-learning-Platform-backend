package com.smart.tutor.lesson;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Lesson Content (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>"The output of this chapter must ONLY be LessonContent" (chapter brief's IMPORTANT section)
 * -- the one and only value {@link LessonDeliveryEngine} produces, mirroring how {@code
 * ConversationResponse} was Chapter 10B's own single per-turn output. Carries every field the
 * brief's OUTPUT section names, in the order listed there: {@link #lessonId()} (Lesson ID), {@link
 * #currentLesson()} (Current Lesson), {@link #currentExecutionStep()} (Current Execution Step),
 * {@link #module()} (Explanation / Examples / Visual Content / Practice Instructions / Learning
 * Objective / Expected Outcome, all bundled in the already-rendered {@link LessonModule}), {@link
 * #timestamp()} (Timestamp), {@link #studentId()} (Student ID), and {@link #sessionId()} (Session
 * ID).
 *
 * <p>Deliberately carries no evaluation, score, or correctness signal anywhere -- the brief's
 * IMPORTANT section is explicit that this chapter must never evaluate a student's answer, perform
 * reasoning, or generate feedback. {@link #module()} is educational content produced by {@link
 * LessonRenderer} from a {@link com.smart.tutor.model.LessonTemplate}; {@link
 * #currentExecutionStep()} is a structural echo of whichever step the underlying {@code
 * TutorSession} is on, the same discipline {@code ConversationResponse#currentTutorStep()} itself
 * followed relative to {@code ExecutionStep} in Chapter 10B.
 */
public record LessonContent(
        String lessonId,
        LessonType currentLesson,
        int currentExecutionStep,
        LessonModule module,
        LocalDateTime timestamp,
        Long studentId,
        Long sessionId) {

    public LessonContent {
        Objects.requireNonNull(lessonId, "lessonId");
        Objects.requireNonNull(currentLesson, "currentLesson");
        Objects.requireNonNull(module, "module");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(studentId, "studentId");
        if (currentExecutionStep < 0) {
            throw new IllegalArgumentException("currentExecutionStep must be >= 0, got " + currentExecutionStep);
        }
    }

    /** Stamps {@link #timestamp()} at construction time -- the single call site {@link
     * LessonFactory} uses to assemble the final content every delivery produces. */
    public static LessonContent of(String lessonId, LessonType currentLesson, int currentExecutionStep,
                                    LessonModule module, Long studentId, Long sessionId) {
        return new LessonContent(lessonId, currentLesson, currentExecutionStep, module,
                LocalDateTime.now(), studentId, sessionId);
    }

    /**
     * The ten lesson kinds named verbatim in the chapter brief's LESSON TYPES section. Nested
     * here rather than as a top-level file, mirroring {@code
     * ConversationResponse.ConversationMessageType}'s own nested-enum convention in Chapter 10B
     * for an enum that only ever appears as one record's field type. {@link LessonManager} is the
     * only class that decides which of these applies on a given delivery; nothing else in this
     * package assigns one directly.
     */
    public enum LessonType {
        CONCEPT_INTRODUCTION,
        THEORY_EXPLANATION,
        WORKED_EXAMPLE,
        VISUAL_ILLUSTRATION,
        CODE_WALKTHROUGH,
        PRACTICE_INSTRUCTION,
        REVISION_SUMMARY,
        ASSESSMENT_PREPARATION,
        LESSON_TRANSITION,
        SESSION_COMPLETION
    }
}
