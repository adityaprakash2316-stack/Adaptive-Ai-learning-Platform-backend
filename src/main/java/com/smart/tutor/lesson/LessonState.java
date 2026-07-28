package com.smart.tutor.lesson;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Lesson State (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>The immutable snapshot of where lesson delivery for one {@code TutorSession} currently
 * stands -- {@link #deliveryCount()}, {@link #lastLessonType()}, {@link #lastStepNumber()}, and
 * {@link #lastStage()} -- mirroring {@code ConversationState}'s exact role from Chapter 10B, one
 * layer further down the architecture. Distinct from {@link LessonContent}: a {@code
 * LessonContent} is one delivered lesson going out to the student, {@code LessonState} is where
 * lesson delivery itself currently stands.
 *
 * <p>Every transition ({@link #withDelivery}) returns a new {@code LessonState} rather than
 * mutating this one. {@link LessonDeliveryService} holds the current, live copy of a given
 * session's state and is responsible for replacing it after each delivery -- mirroring how {@code
 * ConversationService} owns its own live {@code ConversationState} map in Chapter 10B.
 */
public record LessonState(
        LessonPhase phase,
        int deliveryCount,
        LessonContent.LessonType lastLessonType,
        int lastStepNumber,
        String lastStage,
        LocalDateTime updatedAt) {

    public LessonState {
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (deliveryCount < 0) {
            throw new IllegalArgumentException("deliveryCount must be >= 0, got " + deliveryCount);
        }
        if (lastStepNumber < 0) {
            throw new IllegalArgumentException("lastStepNumber must be >= 0, got " + lastStepNumber);
        }
    }

    /** The zero-delivery {@link LessonPhase#STARTED} state every lesson delivery track begins
     * in, before {@link LessonManager} has produced a first {@link LessonContent.LessonType}. */
    public static LessonState initial() {
        return new LessonState(LessonPhase.STARTED, 0, null, 0, null, LocalDateTime.now());
    }

    /**
     * Returns a new state advanced by one delivery: {@code deliveryCount} incremented, {@code
     * lastLessonType}, {@code lastStepNumber}, and {@code lastStage} updated to the values {@link
     * LessonManager} just decided on. Moves {@link #phase()} to {@link LessonPhase#ACTIVE} for
     * every lesson type except {@link LessonContent.LessonType#SESSION_COMPLETION}, which moves
     * it to the terminal {@link LessonPhase#COMPLETED}.
     */
    public LessonState withDelivery(LessonContent.LessonType lessonType, int stepNumber, String stage) {
        Objects.requireNonNull(lessonType, "lessonType");
        LessonPhase nextPhase = lessonType == LessonContent.LessonType.SESSION_COMPLETION
                ? LessonPhase.COMPLETED
                : LessonPhase.ACTIVE;
        return new LessonState(nextPhase, deliveryCount + 1, lessonType, stepNumber, stage, LocalDateTime.now());
    }

    /** Changes only {@link #phase()} -- used when the underlying {@code TutorState} reports
     * {@code PAUSED} without a new lesson delivery having actually been produced yet. */
    public LessonState withPhase(LessonPhase newPhase) {
        Objects.requireNonNull(newPhase, "newPhase");
        return new LessonState(newPhase, deliveryCount, lastLessonType, lastStepNumber, lastStage, LocalDateTime.now());
    }

    public boolean isTerminal() {
        return phase == LessonPhase.COMPLETED;
    }

    /**
     * The lifecycle lesson delivery moves through for one session -- distinct from {@code
     * TutorStatus} (Chapter 10A) and {@code ConversationState.ConversationPhase} (Chapter 10B),
     * since lesson delivery reaches {@link #COMPLETED} only once a {@link
     * LessonContent.LessonType#SESSION_COMPLETION} lesson has actually been rendered.
     */
    public enum LessonPhase {
        STARTED,
        ACTIVE,
        PAUSED,
        COMPLETED
    }
}
