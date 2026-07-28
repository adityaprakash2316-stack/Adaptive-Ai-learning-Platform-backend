package com.smart.tutor.educationalintelligence.model;

/**
 * Overall readiness of a student to proceed with new material, as judged by the Educational
 * Intelligence Integration Engine from the combined output of every upstream educational engine.
 *
 * <p>This is a classification, not a prediction -- it does not run inference and does not decide
 * what a student should study next. It only describes how ready-to-learn the picture painted by
 * the upstream engines currently looks.
 */
public enum LearningReadiness {
    NOT_READY,
    DEVELOPING,
    READY,
    ADVANCED
}
