package com.smart.tutor.service.behavior;

/**
 * Feature bundle BehaviorAnalyzer's rules read from. Kept as a standalone
 * record (rather than passing the StudentBehavior entity straight in) so
 * the rule engine's inputs are explicit and it can be unit-tested without
 * building a JPA entity.
 */
public record BehaviorFeatures(
        Integer attemptCount,
        Integer hintLevel,
        Double confidenceScore,
        Integer reasoningLength,
        Double shortcutProbability,
        Integer timeSpentSeconds,
        Double masteryScore,
        Double verificationScore
) {
    int attemptCountOrZero() { return attemptCount != null ? attemptCount : 0; }
    int hintLevelOrZero() { return hintLevel != null ? hintLevel : 0; }
    double confidenceOrZero() { return confidenceScore != null ? confidenceScore : 0.0; }
    int reasoningLengthOrZero() { return reasoningLength != null ? reasoningLength : 0; }
    double shortcutProbabilityOrZero() { return shortcutProbability != null ? shortcutProbability : 0.0; }
    int timeSpentOrZero() { return timeSpentSeconds != null ? timeSpentSeconds : 0; }
    double masteryOrZero() { return masteryScore != null ? masteryScore : 0.0; }
}
