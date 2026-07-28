package com.smart.tutor.event;

/**
 * Feedback Completed Event (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>Fires once a session's feedback track reaches its final generation -- i.e. a {@code
 * SESSION_SUMMARY}-typed {@code FeedbackResult} was produced (lesson progress at 100%, see {@code
 * FeedbackGenerator#determineType}) -- mirroring {@code InteractionCompletedEvent}'s (Chapter
 * 10D) and {@code LessonAuditedEvent}'s (Chapter 10C) shared role as the one whole-track summary
 * event. {@code feedbackCount} is the final count of feedback generations on this track, letting
 * a listener (such as a future Chapter 10F Continuous Adaptation Engine) know the track is done
 * without polling feedback history itself. Expected call shape: {@code new
 * FeedbackCompletedEvent(tutorSessionId, studentId, feedbackCount)}.
 */
public record FeedbackCompletedEvent(String tutorSessionId, Long studentId, int feedbackCount) {
}
