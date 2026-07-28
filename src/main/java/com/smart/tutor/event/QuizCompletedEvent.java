package com.smart.tutor.event;

import java.time.LocalDateTime;

/**
 * Fired after QuizService finishes generating and persisting a batch of
 * quiz/interview questions for a student. "Completed" here means the
 * generation-and-persist step is done, not that the student has answered
 * the questions yet -- there is no answer-submission workflow in this
 * codebase to hang a "student finished the quiz" event off of.
 */
public record QuizCompletedEvent(
        Long studentId,
        Long conceptId,
        int questionCount,
        String quizType, // QUIZ or INTERVIEW
        LocalDateTime occurredAt
) {
    public QuizCompletedEvent {
        if (occurredAt == null) {
            occurredAt = LocalDateTime.now();
        }
    }
}
