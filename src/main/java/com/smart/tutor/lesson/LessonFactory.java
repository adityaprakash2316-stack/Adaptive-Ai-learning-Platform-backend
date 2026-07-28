package com.smart.tutor.lesson;

import com.smart.tutor.lesson.LessonManager.LessonDecision;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Lesson Factory (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Assembles the final {@link LessonContent} from an already-decided {@link LessonDecision}
 * and an already-rendered {@link LessonModule} -- mirrors {@code ConversationFactory}'s role as
 * the one class in its package responsible for final assembly in Chapter 10B. {@link #build} is
 * the single call site that derives {@link LessonContent#lessonId()} from a {@code
 * TutorSession}'s {@code tutorSessionId}; every other class in this package receives an
 * already-built {@link LessonContent} rather than constructing one directly.
 *
 * <p>{@code lessonId} is deliberately deterministic ({@code "lesson-" + tutorSessionId + "-" +
 * currentExecutionStep}) -- one lesson delivery per step per tutor session, matching the brief's
 * HIGH LEVEL ARCHITECTURE diagram, which places exactly one Lesson Delivery Engine box beneath
 * one {@code ExecutionPlan} box.
 */
@Component
public class LessonFactory {

    public LessonContent build(LessonContext context, LessonDecision decision, LessonModule module) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(decision, "decision");
        Objects.requireNonNull(module, "module");

        int currentExecutionStep = context.currentStep() == null ? 0 : context.currentStep().stepNumber();
        String lessonId = "lesson-" + context.tutorSessionId() + "-" + currentExecutionStep;

        return LessonContent.of(
                lessonId,
                decision.lessonType(),
                currentExecutionStep,
                module,
                context.studentId(),
                context.sessionId());
    }
}
