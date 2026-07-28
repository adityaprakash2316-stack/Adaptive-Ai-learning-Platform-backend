package com.smart.tutor.service;

import com.smart.tutor.dto.AiTutorResponse;
import com.smart.tutor.dto.ValidationResult;
import com.smart.tutor.model.TutoringSession;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Central gate every AiTutorResponse must pass through before TutoringService
 * is allowed to act on it. This is deliberately separate from TutoringService
 * so validation rules live in one place and can be unit-tested in isolation.
 */
@Component
public class AiResponseValidator {

    public static final double MIN_ACCEPTABLE_CONFIDENCE = 0.70;

    private static final Set<String> VALID_STATES = Set.of(
            "ACTIVE", "VERIFYING", "MASTERED", "SURFACE_ONLY", "STILL_CONFUSED");

    // legal nextState transitions per current session status
    private static final Map<TutoringSession.Status, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            TutoringSession.Status.ACTIVE, Set.of("ACTIVE", "VERIFYING"),
            TutoringSession.Status.VERIFYING, Set.of("VERIFYING", "MASTERED", "SURFACE_ONLY", "STILL_CONFUSED")
    );

    public ValidationResult validate(AiTutorResponse response, TutoringSession.Status currentStatus) {
        List<String> issues = new ArrayList<>();

        if (response == null) {
            return ValidationResult.invalid(List.of("Response was null"));
        }
        if (response.getHint() == null || response.getHint().isBlank()) {
            issues.add("Missing or blank 'hint' field");
        }
        if (response.getNextState() == null || !VALID_STATES.contains(response.getNextState().trim().toUpperCase())) {
            issues.add("Invalid or missing 'nextState': " + response.getNextState());
        } else {
            String proposed = response.getNextState().trim().toUpperCase();
            Set<String> allowed = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of());
            if (!allowed.contains(proposed)) {
                issues.add("Illegal transition from " + currentStatus + " to " + proposed);
            }
        }
        if (response.getConfidence() == null) {
            issues.add("Missing 'confidence' field");
        } else if (response.getConfidence() < 0.0 || response.getConfidence() > 1.0) {
            issues.add("Confidence out of range: " + response.getConfidence());
        }

        return issues.isEmpty() ? ValidationResult.ok() : ValidationResult.invalid(issues);
    }

    /** Low-confidence check used independently of hard validation (e.g. to gate terminal verdicts). */
    public boolean isConfidentEnough(AiTutorResponse response) {
        return response.getConfidence() != null && response.getConfidence() >= MIN_ACCEPTABLE_CONFIDENCE;
    }
}
