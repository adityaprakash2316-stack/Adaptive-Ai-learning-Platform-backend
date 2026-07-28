package com.smart.tutor.service.behavior;

import org.springframework.stereotype.Component;

/**
 * Behavior Analyzer (Phase 2, Module 5).
 *
 * A deliberately transparent, rule-based classifier -- not a model, not
 * an LLM call. Every rule here is written down and testable, per the
 * project's core constraint that Spring Boot (not the AI) drives
 * decisions. This is what BehaviorLogger runs for HINT and VERIFICATION
 * rows, where there's enough signal (hint level, attempts, confidence,
 * reasoning length) for a label to mean something.
 *
 * Rules are evaluated in priority order and the first match wins --
 * ordered from "most specific / most actionable for a teacher" to
 * "general fallback". FRUSTRATED and CONFUSED are checked before the
 * positive labels because a struggling signal should never be masked by
 * a coincidentally-high confidence score.
 */
@Component
public class BehaviorAnalyzer {

    // Thresholds are intentionally centralized and named -- tune here, not
    // scattered through the rule bodies.
    private static final double LOW_CONFIDENCE = 0.4;
    private static final double HIGH_CONFIDENCE = 0.75;
    private static final int HIGH_HINT_LEVEL = 3;
    private static final int MANY_ATTEMPTS = 4;
    private static final double HIGH_SHORTCUT_PROBABILITY = 0.5;
    private static final int MINIMAL_REASONING_LENGTH = 40;
    private static final int LONG_TIME_SPENT_SECONDS = 480; // 8 minutes on a single turn
    private static final double HIGH_MASTERY = 0.8;
    private static final double LOW_MASTERY = 0.3;

    public BehaviorPrediction predict(BehaviorFeatures f) {
        // FRUSTRATED: many failed attempts, leaning hard on hints already.
        if (f.attemptCountOrZero() >= MANY_ATTEMPTS && f.hintLevelOrZero() >= HIGH_HINT_LEVEL) {
            return new BehaviorPrediction(BehaviorLabel.FRUSTRATED, 0.85,
                    "Offer a worked example or step in directly -- hints alone aren't landing.");
        }

        // CONFUSED: needed a lot of hints and still isn't confident.
        if (f.hintLevelOrZero() >= HIGH_HINT_LEVEL && f.confidenceOrZero() < LOW_CONFIDENCE) {
            return new BehaviorPrediction(BehaviorLabel.CONFUSED, 0.8,
                    "Re-explain the core idea with a different example before the next hint.");
        }

        // GUESSING: shortcut-seeking flagged, or many attempts with almost no reasoning shown.
        if (f.shortcutProbabilityOrZero() >= HIGH_SHORTCUT_PROBABILITY
                || (f.attemptCountOrZero() >= MANY_ATTEMPTS && f.reasoningLengthOrZero() < MINIMAL_REASONING_LENGTH)) {
            return new BehaviorPrediction(BehaviorLabel.GUESSING, 0.75,
                    "Ask the student to explain their reasoning before offering the next hint.");
        }

        // NEEDS_PREREQUISITE: struggling at a fundamental level -- low mastery, many attempts.
        if (f.masteryOrZero() < LOW_MASTERY && f.attemptCountOrZero() >= MANY_ATTEMPTS) {
            return new BehaviorPrediction(BehaviorLabel.NEEDS_PREREQUISITE, 0.7,
                    "Recommend reviewing a prerequisite concept before continuing here.");
        }

        // LOSING_FOCUS: a single turn dragging on far longer than usual.
        if (f.timeSpentOrZero() >= LONG_TIME_SPENT_SECONDS) {
            return new BehaviorPrediction(BehaviorLabel.LOSING_FOCUS, 0.6,
                    "Suggest a short break, or switch to a lighter warm-up question.");
        }

        // MEMORIZING: verification confidence lags well behind hint-turn confidence --
        // got the mechanics right but can't explain it under a transfer question.
        if (f.verificationScore() != null && f.confidenceScore() != null
                && f.verificationScore() < LOW_CONFIDENCE && f.confidenceOrZero() >= HIGH_CONFIDENCE) {
            return new BehaviorPrediction(BehaviorLabel.MEMORIZING, 0.7,
                    "Probe with a transfer question in a new context to check real understanding.");
        }

        // FAST_LEARNER: solved it with minimal attempts and minimal hints.
        if (f.attemptCountOrZero() <= 1 && f.hintLevelOrZero() == 0 && f.confidenceOrZero() >= HIGH_CONFIDENCE) {
            return new BehaviorPrediction(BehaviorLabel.FAST_LEARNER, 0.8,
                    "Consider offering a harder variant or moving ahead in the path.");
        }

        // READY_FOR_CHALLENGE: mastery is already high for this concept.
        if (f.masteryOrZero() >= HIGH_MASTERY) {
            return new BehaviorPrediction(BehaviorLabel.READY_FOR_CHALLENGE, 0.75,
                    "Introduce a harder problem or the next concept in the path.");
        }

        // REASONING: deep engagement -- long reasoning trace, solid confidence, low hint reliance.
        if (f.reasoningLengthOrZero() > 200 && f.confidenceOrZero() >= HIGH_CONFIDENCE && f.hintLevelOrZero() <= 1) {
            return new BehaviorPrediction(BehaviorLabel.REASONING, 0.8,
                    "Keep encouraging explanation-first answers -- this is working well.");
        }

        // MOTIVATED: quick, confident success.
        if (f.attemptCountOrZero() <= 2 && f.confidenceOrZero() >= HIGH_CONFIDENCE) {
            return new BehaviorPrediction(BehaviorLabel.MOTIVATED, 0.65,
                    "Positive reinforcement, then move to the next concept.");
        }

        // Fallback: nothing unusual detected.
        return new BehaviorPrediction(BehaviorLabel.ON_TRACK, 0.5,
                "Continue with the current pacing.");
    }
}
