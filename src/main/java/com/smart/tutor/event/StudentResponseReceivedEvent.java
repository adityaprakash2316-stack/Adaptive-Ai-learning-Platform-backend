package com.smart.tutor.event;

/**
 * Student Response Received Event (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Fires as soon as a {@code StudentResponse} has been accepted for evaluation, before {@code
 * InteractionAnalyzer} has produced an {@code InteractionEvaluation} for it -- the earliest
 * observability point in one interaction's lifecycle, mirroring {@code
 * ConversationMessageGeneratedEvent}'s per-turn granularity from Chapter 10B. {@code skipped}
 * carries {@code StudentAnswer#skipped()} so a listener can distinguish an actual submission from
 * a skip without waiting for the evaluation event that follows. Expected call shape: {@code new
 * StudentResponseReceivedEvent(tutorSessionId, studentId, currentExecutionStep, skipped)}.
 */
public record StudentResponseReceivedEvent(String tutorSessionId, Long studentId, int currentExecutionStep,
                                             boolean skipped) {
}
