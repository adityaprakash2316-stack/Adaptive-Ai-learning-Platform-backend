package com.smart.tutor.event;

/**
 * Feedback Generated Event (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Fires once {@code ReflectionAnalyzer} has produced a {@code ReflectionProfile} and {@code
 * FeedbackGenerator} has produced its worded content -- the feedback-package equivalent of {@code
 * InteractionEvaluatedEvent} (Chapter 10D) and {@code LessonRenderedEvent} (Chapter 10C): the one
 * event per package that carries the actual computed outcome, not merely a lifecycle marker.
 * {@code feedbackType} and {@code feedbackConfidenceOverall} are carried as a plain {@code
 * String}/{@code double} rather than the domain {@code FeedbackResult.FeedbackType}/{@code
 * FeedbackConfidence} types, mirroring {@code InteractionEvaluatedEvent}'s own plain-value
 * convention for keeping the {@code event} package independent of {@code feedback}'s richer value
 * types. Expected call shape: {@code new FeedbackGeneratedEvent(feedbackId, tutorSessionId,
 * studentId, result.feedbackType().name(), result.feedbackConfidence().overall())}.
 */
public record FeedbackGeneratedEvent(String feedbackId, String tutorSessionId, Long studentId,
                                      String feedbackType, double feedbackConfidenceOverall) {
}
