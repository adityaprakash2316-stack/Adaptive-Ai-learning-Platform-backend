package com.smart.tutor.service.behavior;

/**
 * The fixed label set BehaviorAnalyzer assigns. Deliberately a closed
 * enum rather than a free-text string on the analyzer side (StudentBehavior
 * itself stores the name() as a String so it stays schema-flexible for
 * Phase 3) -- keeps the rule engine exhaustive-switchable and typo-proof.
 */
public enum BehaviorLabel {
    CONFUSED,
    GUESSING,
    MEMORIZING,
    REASONING,
    FRUSTRATED,
    MOTIVATED,
    READY_FOR_CHALLENGE,
    NEEDS_PREREQUISITE,
    LOSING_FOCUS,
    FAST_LEARNER,
    ON_TRACK
}
