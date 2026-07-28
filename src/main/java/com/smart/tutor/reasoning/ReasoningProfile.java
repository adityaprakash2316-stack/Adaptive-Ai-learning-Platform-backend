package com.smart.tutor.reasoning;

/**
 * Reasoning Profile (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * "Represents the student's current cognitive state." Every field here
 * is a plain analytical reading -- a state label or a 0.0-1.0 score --
 * never a recommendation. {@link ReasoningAnalyzer} is the only writer;
 * this class holds no logic of its own, matching this package's
 * "analyze, never decide" boundary (see {@link ReasoningEngine}'s
 * javadoc for the full architectural rationale).
 */
public record ReasoningProfile(
        LearningState currentLearningState,
        double learningStability,
        double learningConsistency,
        double reasoningStability,
        double confidenceStability,
        double knowledgeReadiness,
        double cognitiveReadiness,
        double learningMomentum,
        double attentionQuality,
        double memoryUtilization,
        double currentCognitiveLoad,
        double conceptReadiness,
        MemoryStatus memoryStatus
) {
    /** "Current Learning State" -- a coarse categorical read of trajectory + mastery, not a
     * numeric score, since the chapter brief asks for a *state* here specifically (distinct
     * from the various stability/readiness scores, which stay numeric). */
    public enum LearningState {
        /** No/minimal history yet -- too little signal to characterize a trajectory. */
        EARLY_STAGE,
        /** Mastery/confidence trending upward. */
        IMPROVING,
        /** Mastery/confidence holding steady, neither rising nor falling meaningfully. */
        STABLE,
        /** Mastery/confidence trending downward. */
        DECLINING,
        /** Low mastery combined with high hint dependency and/or low consistency. */
        STRUGGLING
    }
    /** "Memory Status" -- the chapter brief's OUTPUT section lists this as its own field on
     * ReasoningResult; kept as a small enum here (rather than reusing memoryUtilization's raw
     * score) since a human-facing status label and a 0-1 utilization score answer two different
     * questions ("is memory data even usable" vs. "how strong is retention"). */
    public enum MemoryStatus {
        UNKNOWN,
        WEAK,
        MODERATE,
        STRONG
    }
}
