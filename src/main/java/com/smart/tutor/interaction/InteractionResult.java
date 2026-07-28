package com.smart.tutor.interaction;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Interaction Result (Chapter 10D -- Student Interaction Engine).
 *
 * <p>"Return ONLY InteractionResult" (chapter brief's IMPORTANT section) -- the one and only value
 * {@link StudentInteractionEngine} produces, mirroring how {@code LessonContent} was Chapter
 * 10C's own single-output discipline, and {@code ConversationResponse} was Chapter 10B's. Carries
 * every field the brief's OUTPUT section names, in the order listed there: {@link
 * #interactionId()} (Interaction ID), {@link #interactionScore()} (Interaction Score), {@link
 * #accuracy()} (Accuracy), {@link #confidence()} (Confidence), {@link #engagement()}
 * (Engagement), {@link #participation()} (Participation), {@link #correctness()} (Correctness),
 * {@link #currentStep()} (Current Step), {@link #currentLesson()} (Current Lesson), {@link
 * #timestamp()} (Timestamp), {@link #studentId()} (Student ID), and {@link #sessionId()} (Session
 * ID).
 *
 * <p>Deliberately carries no strategy, memory, or profile-update field anywhere -- the brief's
 * IMPORTANT section is explicit that this chapter must never update {@code
 * StudentLearningProfile}, modify Memory, or change tutoring strategy. Everything here describes
 * only what happened in <em>this</em> interaction; {@link #completionScore()} and {@link
 * #summary()} are included because {@link InteractionEvaluation} already computed them and the
 * brief's own documentation goal ("Explain how Chapter 10E will consume InteractionResult") is
 * best served by carrying the full evaluation rather than a truncated subset of it.
 *
 * <p><b>Forward dependency:</b> a future {@code InteractionFactory} (chapter brief CREATE
 * PACKAGE item 21, next batch) is expected to become the single assembly call site for this
 * record, mirroring {@code LessonFactory}'s role assembling {@code LessonContent} in Chapter 10C.
 * Until it lands, {@link #of} below is the interim assembly point {@link InteractionService} uses
 * directly.
 */
public record InteractionResult(
        String interactionId,
        InteractionScore interactionScore,
        InteractionScore accuracy,
        InteractionConfidence confidence,
        InteractionScore engagement,
        InteractionScore participation,
        InteractionScore completionScore,
        InteractionEvaluation.CorrectnessLevel correctness,
        int currentStep,
        com.smart.tutor.lesson.LessonContent.LessonType currentLesson,
        InteractionSummary summary,
        LocalDateTime timestamp,
        Long studentId,
        Long sessionId) {

    public InteractionResult {
        Objects.requireNonNull(interactionId, "interactionId");
        Objects.requireNonNull(interactionScore, "interactionScore");
        Objects.requireNonNull(accuracy, "accuracy");
        Objects.requireNonNull(confidence, "confidence");
        Objects.requireNonNull(engagement, "engagement");
        Objects.requireNonNull(participation, "participation");
        Objects.requireNonNull(completionScore, "completionScore");
        Objects.requireNonNull(correctness, "correctness");
        Objects.requireNonNull(summary, "summary");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(studentId, "studentId");
        if (currentStep < 0) {
            throw new IllegalArgumentException("currentStep must be >= 0, got " + currentStep);
        }
    }

    /** Stamps {@link #timestamp()} at construction time -- the interim single call site {@link
     * InteractionService} uses to assemble the final result every evaluated interaction produces,
     * until a future {@code InteractionFactory} takes over this role (see class-level docs). */
    public static InteractionResult of(String interactionId, InteractionEvaluation evaluation, int currentStep,
                                        com.smart.tutor.lesson.LessonContent.LessonType currentLesson,
                                        InteractionSummary summary, Long studentId, Long sessionId) {
        Objects.requireNonNull(evaluation, "evaluation");
        return new InteractionResult(
                interactionId,
                evaluation.overallScore(),
                evaluation.accuracyScore(),
                evaluation.confidence(),
                evaluation.engagementScore(),
                evaluation.participationScore(),
                evaluation.completionScore(),
                evaluation.correctness(),
                currentStep,
                currentLesson,
                summary,
                LocalDateTime.now(),
                studentId,
                sessionId);
    }
}
