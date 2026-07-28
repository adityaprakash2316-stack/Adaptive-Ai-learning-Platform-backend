package com.smart.tutor.service.behavior;

import com.smart.tutor.model.StudentBehavior;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Data Quality (Phase 2, Module 10).
 *
 * Every StudentBehavior row must pass this before BehaviorService persists
 * it. Kept as its own class so the validation rules are visible and
 * testable in one place, same rationale as AiResponseValidator in Phase 1.
 */
@Component
public class BehaviorValidator {

    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) { super(message); }
    }

    public void validate(StudentBehavior behavior) {
        if (behavior.getStudentId() == null) {
            throw new ValidationException("StudentBehavior requires a studentId");
        }
        if (behavior.getSource() == null || behavior.getSource().isBlank()) {
            throw new ValidationException("StudentBehavior requires a non-blank source");
        }
        if (behavior.getTimestamp() == null) {
            throw new ValidationException("StudentBehavior requires a timestamp");
        }
        if (behavior.getTimestamp().isAfter(LocalDateTime.now().plusMinutes(1))) {
            throw new ValidationException("StudentBehavior timestamp cannot be in the future: " + behavior.getTimestamp());
        }

        requireUnitInterval(behavior.getQuizScore(), "quizScore");
        requireUnitInterval(behavior.getVerificationScore(), "verificationScore");
        requireUnitInterval(behavior.getMasteryScore(), "masteryScore");
        requireUnitInterval(behavior.getConfidenceScore(), "confidenceScore");
        requireUnitInterval(behavior.getShortcutProbability(), "shortcutProbability");
        requireUnitInterval(behavior.getTransferQuestionScore(), "transferQuestionScore");

        if (behavior.getAttemptCount() != null && behavior.getAttemptCount() < 0) {
            throw new ValidationException("attemptCount cannot be negative");
        }
        if (behavior.getHintLevel() != null && behavior.getHintLevel() < 0) {
            throw new ValidationException("hintLevel cannot be negative");
        }
        if (behavior.getTimeSpentSeconds() != null && behavior.getTimeSpentSeconds() < 0) {
            throw new ValidationException("timeSpentSeconds cannot be negative");
        }
    }

    private void requireUnitInterval(Double value, String fieldName) {
        if (value != null && (value < 0.0 || value > 1.0)) {
            throw new ValidationException(fieldName + " must be within [0.0, 1.0], was " + value);
        }
    }
}
