package com.smart.tutor.lesson;

import com.smart.tutor.adaptive.TutorStatus;
import com.smart.tutor.lesson.LessonContent.LessonType;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Lesson Manager (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>"Controls lesson progression" (chapter brief's RESPONSIBILITIES section). The only class in
 * this package that chooses a {@link LessonType} and advances {@link LessonState} -- a pure,
 * deterministic, stateless function of the *structural* signals already sitting on {@link
 * LessonContext} (the current {@link LessonStep}'s {@code action}, checkpoint flags, {@code
 * TutorStatus}, and stage changes via {@link LessonSequence}). It never inspects rendered lesson
 * text, never scores a student's answer, and never asks whether a step "went well" -- exactly the
 * boundary the brief's IMPORTANT section draws ("Do NOT perform reasoning... Do NOT select
 * strategies... Do NOT evaluate student answers").
 *
 * <p>{@link #actionToLessonType(String)} is the single source of truth mapping an {@code
 * ExecutionAction} constant name (carried structurally on {@link LessonStep#action()}, never as a
 * live {@code ExecutionAction} enum reference) onto one of the ten {@link LessonType} constants --
 * mirroring {@code ExecutionStage.of(ExecutionAction)}'s own exhaustive-switch discipline in
 * Chapter 9F. <b>Design assumption flagged for verification:</b> since this chapter never reads
 * Learning Diagnosis or Strategy Selection output (see the brief's INPUT section), the mapping is
 * necessarily structural rather than pedagogical -- {@code TEACHING_METHOD} maps to {@code
 * CODE_WALKTHROUGH} and {@code DIFFICULTY_PROGRESSION} maps to {@code VISUAL_ILLUSTRATION} as a
 * deterministic default, not because every teaching-method step is code or every
 * difficulty-progression step is visual.
 */
@Component
public class LessonManager {

    /**
     * Decides the next {@link LessonType} for {@code context}, and advances its {@link
     * LessonState} to reflect that decision. {@link LessonRenderer} is expected to call this
     * exactly once per delivery, before rendering any {@link LessonModule}.
     */
    public LessonDecision decide(LessonContext context) {
        Objects.requireNonNull(context, "context");

        LessonState state = context.lessonState();
        LessonStep step = context.currentStep();
        int stepNumber = step == null ? 0 : step.stepNumber();

        LessonSequence sequence = step == null
                ? new LessonSequence(0, context.totalSteps(), "", false)
                : LessonSequence.of(step, context.totalSteps(), state.lastStage());

        LessonType type;

        if (isTerminalTutorStatus(context.tutorStatus())) {
            type = LessonType.SESSION_COMPLETION;
        } else if (context.blockingCheckpoint() || context.checkpoint()) {
            type = LessonType.ASSESSMENT_PREPARATION;
        } else if (sequence.stageChanged() && !sequence.firstStep()) {
            type = LessonType.LESSON_TRANSITION;
        } else if (step == null) {
            type = LessonType.LESSON_TRANSITION;
        } else {
            type = actionToLessonType(step.action());
        }

        LessonState nextState = state.withDelivery(type, stepNumber, step == null ? state.lastStage() : step.stage());
        return new LessonDecision(type, sequence, nextState);
    }

    /**
     * Maps one {@code ExecutionAction} constant name (see {@code
     * com.smart.tutor.execution.ExecutionAction}, never imported here directly) onto a {@link
     * LessonType}. Every one of the twelve {@code ExecutionAction} constants is covered
     * explicitly, mirroring {@code ExecutionStage.of}'s exhaustive-switch discipline; an unknown
     * action name falls back to {@link LessonType#THEORY_EXPLANATION} rather than throwing, the
     * same graceful-default posture {@code ConversationManager#defaultTemplateFor} takes for a
     * missing template row.
     */
    public LessonType actionToLessonType(String action) {
        if (action == null) {
            return LessonType.THEORY_EXPLANATION;
        }
        return switch (action) {
            case "INTRODUCTION" -> LessonType.CONCEPT_INTRODUCTION;
            case "CONCEPT_EXPLANATION" -> LessonType.THEORY_EXPLANATION;
            case "TEACHING_METHOD" -> LessonType.CODE_WALKTHROUGH;
            case "EXAMPLE" -> LessonType.WORKED_EXAMPLE;
            case "PRACTICE" -> LessonType.PRACTICE_INSTRUCTION;
            case "DIFFICULTY_PROGRESSION" -> LessonType.VISUAL_ILLUSTRATION;
            case "KNOWLEDGE_CHECK", "MINI_ASSESSMENT", "CONFIDENCE_CHECK" -> LessonType.ASSESSMENT_PREPARATION;
            case "REVISION" -> LessonType.REVISION_SUMMARY;
            case "FEEDBACK_CHECKPOINT" -> LessonType.LESSON_TRANSITION;
            case "SESSION_COMPLETION" -> LessonType.SESSION_COMPLETION;
            default -> LessonType.THEORY_EXPLANATION;
        };
    }

    private static boolean isTerminalTutorStatus(TutorStatus status) {
        return status == TutorStatus.COMPLETED || status == TutorStatus.CANCELLED;
    }

    /**
     * One {@link #decide(LessonContext)} call's result: the {@link LessonType} chosen, the {@link
     * LessonSequence} it was chosen from, and the {@link LessonState} lesson delivery now sits
     * in. Bundled the same way {@code DialogueManager.DialogueDecision} bundles a message type
     * and state in Chapter 10B -- {@link LessonRenderer} needs all three to build the eventual
     * {@link LessonModule}.
     */
    public record LessonDecision(LessonType lessonType, LessonSequence sequence, LessonState nextState) {

        public LessonDecision {
            Objects.requireNonNull(lessonType, "lessonType");
            Objects.requireNonNull(sequence, "sequence");
            Objects.requireNonNull(nextState, "nextState");
        }
    }
}
