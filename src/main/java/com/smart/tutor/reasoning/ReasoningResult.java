package com.smart.tutor.reasoning;

import java.time.LocalDateTime;

/**
 * Reasoning Result (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * The one and only output of this chapter, per the brief's explicit
 * "THE OUTPUT OF THIS CHAPTER MUST ONLY BE ReasoningResult." Exactly
 * the fields the brief's OUTPUT section lists -- Reasoning ID, Summary,
 * Confidence, Current Learning State, Learning Stability, Knowledge
 * Readiness, Cognitive Readiness, Memory Status, Explanation, Timestamp,
 * Student ID, Session ID -- plus the full {@link ReasoningProfile} for
 * any caller (Chapter 9C) that needs the complete set of readings, not
 * just the six headline ones the brief calls out by name.
 *
 * Deliberately has no "recommendation," "action," "strategy," or
 * "decision" field, and never will -- adding one would turn this
 * chapter into Chapter 9C's Learning Diagnosis Engine or beyond. Chapter
 * 9C consumes this record as its own sole input, the same one-way
 * relationship this chapter has with DecisionContext.
 */
public record ReasoningResult(
        String reasoningId,
        Long studentId,
        Long sessionId,
        String contextId,
        ReasoningSummary summary,
        ReasoningConfidence confidence,
        ReasoningProfile.LearningState currentLearningState,
        double learningStability,
        double knowledgeReadiness,
        double cognitiveReadiness,
        ReasoningProfile.MemoryStatus memoryStatus,
        ReasoningExplanation explanation,
        ReasoningProfile profile,
        LocalDateTime timestamp
) {
}
