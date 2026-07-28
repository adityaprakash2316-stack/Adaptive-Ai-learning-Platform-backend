package com.smart.tutor.adaptation;

/**
 * Adaptation State (Chapter 10F -- Continuous Adaptation Engine).
 *
 * <p>The qualitative classification {@link AdaptationAnalyzer} derives from a session's blended
 * accuracy, engagement, confidence, and completion signals -- ordered from lowest overall
 * performance ({@link #STRUGGLING}) to highest ({@link #EXCELLING}).
 */
public enum AdaptationState {
    STRUGGLING,
    DEVELOPING,
    PROGRESSING,
    PROFICIENT,
    EXCELLING
}
