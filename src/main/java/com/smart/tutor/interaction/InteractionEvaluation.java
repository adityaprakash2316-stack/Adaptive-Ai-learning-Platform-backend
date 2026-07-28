package com.smart.tutor.interaction;

import java.util.Objects;

/**
 * Interaction Evaluation (Chapter 10D -- Student Interaction Engine).
 *
 * <p>The complete output of one {@link InteractionAnalyzer#analyze(InteractionContext)} call --
 * every signal named in the chapter brief's EVALUATE and CALCULATE sections, bundled into one
 * value: {@link #correctness()} (Correct / Incorrect / Partial / Skipped), {@link
 * #accuracyScore()}, {@link #confidence()}, {@link #engagementScore()}, {@link
 * #participationScore()}, {@link #completionScore()}, and the single rolled-up {@link
 * #overallScore()} (the brief's plain "Interaction Score"). {@link InteractionManager} consumes
 * this to advance {@link InteractionState}; {@link InteractionResult} carries a copy of its
 * fields back to the caller.
 *
 * <p>Deliberately carries no strategy, memory, or profile-update signal anywhere -- the brief's
 * IMPORTANT section is explicit that this chapter must never change tutoring strategy or update
 * the student's permanent profile. This is a same-session-only assessment, discarded by every
 * caller above {@link InteractionService} except as a durable {@code InteractionHistory} row.
 */
public record InteractionEvaluation(
        CorrectnessLevel correctness,
        InteractionScore accuracyScore,
        InteractionConfidence confidence,
        InteractionScore engagementScore,
        InteractionScore participationScore,
        InteractionScore completionScore,
        InteractionScore overallScore) {

    public InteractionEvaluation {
        Objects.requireNonNull(correctness, "correctness");
        Objects.requireNonNull(accuracyScore, "accuracyScore");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(engagementScore, "engagementScore");
        Objects.requireNonNull(participationScore, "participationScore");
        Objects.requireNonNull(completionScore, "completionScore");
        Objects.requireNonNull(overallScore, "overallScore");
    }

    /**
     * The four response outcomes named verbatim in the chapter brief's EVALUATE section ("Correct
     * Answer", "Incorrect Answer", "Partial Understanding", "Skipped Question"). {@link
     * InteractionAnalyzer} is the only class that assigns one; nothing else in this package
     * decides correctness directly. Nested here rather than as a top-level file, mirroring {@code
     * LessonContent.LessonType}'s own nested-enum convention in Chapter 10C for an enum that
     * appears as more than one record's field type ({@link InteractionEvaluation#correctness()}
     * and {@code InteractionState#lastCorrectness()}).
     */
    public enum CorrectnessLevel {
        CORRECT,
        INCORRECT,
        PARTIAL,
        SKIPPED
    }
}
