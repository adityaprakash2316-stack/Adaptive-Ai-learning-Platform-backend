package com.smart.tutor.strategy;
/**
 * Strategy Type (Chapter 9D -- Strategy Selection Engine).
 *
 * The chapter brief's "SUPPORTED STRATEGIES" list, as a closed enum
 * rather than free-text strings, so {@link StrategyAnalyzer}, {@link
 * StrategySelector}, and every persistence/DTO type in this package can
 * reference a strategy without any risk of a typo'd name drifting out
 * of sync between classes. Adding a fifteenth strategy means adding one
 * enum constant plus one new {@link TeachingStrategy}
 * implementation -- nothing else in this package changes, which is what
 * lets {@link StrategyAnalyzer} avoid a hardcoded if/else chain over
 * strategy names.
 */
public enum StrategyType {
    VISUAL_LEARNING,
    CODE_FIRST,
    THEORY_FIRST,
    PRACTICE_FIRST,
    REVISION,
    INTERVIEW_PREPARATION,
    CHALLENGE,
    MEMORY_RECOVERY,
    CONFIDENCE_BUILDING,
    ADAPTIVE_DIFFICULTY,
    PROJECT_BASED_LEARNING,
    CONCEPT_FIRST,
    EXAMPLE_FIRST,
    INTERACTIVE_LEARNING
}
