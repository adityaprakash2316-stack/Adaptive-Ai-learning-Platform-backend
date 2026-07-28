package com.smart.tutor.event;

/**
 * Interaction Completed Event (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Fires once {@code InteractionState} reaches {@code
 * InteractionState.InteractionPhase#COMPLETED} for a given {@code tutorSessionId} -- i.e. the
 * underlying {@code TutorSession} has reached a terminal {@code TutorStatus} (see {@code
 * InteractionManager#process}) -- mirroring {@code LessonAuditedEvent}'s (Chapter 10C) and {@code
 * ConversationCompletedEvent}'s (Chapter 10B) shared role as the one whole-track summary event.
 * {@code interactionCount} is the final count of evaluated responses on this track, letting a
 * listener (such as a future Chapter 10E Feedback &amp; Reflection Engine) know the track is done
 * without polling {@code InteractionState} itself. Expected call shape: {@code new
 * InteractionCompletedEvent(tutorSessionId, studentId, interactionCount)}.
 */
public record InteractionCompletedEvent(String tutorSessionId, Long studentId, int interactionCount) {
}
