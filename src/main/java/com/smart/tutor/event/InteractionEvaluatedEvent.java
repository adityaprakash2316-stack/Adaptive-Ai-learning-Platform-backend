package com.smart.tutor.event;

/**
 * Interaction Evaluated Event (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Fires once {@code InteractionAnalyzer} has produced an {@code InteractionEvaluation} and
 * {@code InteractionManager} has advanced {@code InteractionState} -- the interaction-package
 * equivalent of {@code LessonRenderedEvent} (Chapter 10C) and {@code
 * ConversationMessageGeneratedEvent} (Chapter 10B): the one event per package that carries the
 * actual computed outcome, not merely a lifecycle marker. {@code correctness} and {@code
 * interactionScore} are carried as a plain {@code String}/{@code double} rather than the domain
 * {@code InteractionEvaluation.CorrectnessLevel}/{@code InteractionScore} types, mirroring {@code
 * LessonRenderedEvent#lessonType()}'s own plain-{@code String} convention for keeping the {@code
 * event} package independent of {@code interaction}'s richer value types. Expected call shape:
 * {@code new InteractionEvaluatedEvent(interactionId, tutorSessionId, studentId,
 * evaluation.correctness().name(), evaluation.overallScore().value())}.
 */
public record InteractionEvaluatedEvent(String interactionId, String tutorSessionId, Long studentId,
                                          String correctness, double interactionScore) {
}
