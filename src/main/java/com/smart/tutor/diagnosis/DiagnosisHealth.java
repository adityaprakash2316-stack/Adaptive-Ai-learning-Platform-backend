package com.smart.tutor.diagnosis;

/**
 * Diagnosis Health (Chapter 9C production hardening -- Diagnosis
 * Validator).
 *
 * The numeric counterpart to {@link DiagnosisValidationReport}, mirroring
 * the split {@code com.smart.tutor.decisioncontext.health.ContextHealthScore}
 * draws in Chapter 9A: a findings list answers "is this diagnosis usable
 * and what's wrong with it," while this record answers "on a 0.0-1.0
 * scale, how healthy is it" -- useful for a dashboard trend line or an
 * alerting threshold where a boolean valid/invalid flag alone would be
 * too coarse.
 *
 * <p>The three component scores map directly onto the chapter brief's
 * three stated responsibilities for this validator:
 * <ul>
 *   <li>{@code completeness} -- "verify diagnosis completeness"</li>
 *   <li>{@code confidence} -- "validate confidence"</li>
 *   <li>{@code consistency} -- "detect inconsistent diagnosis"</li>
 * </ul>
 * {@code overall} is a weighted average computed by {@link
 * LearningDiagnosisValidator#health}, not a plain mean -- see that
 * class's javadoc for the weights and the reasoning behind them.
 */
public record DiagnosisHealth(double overall, double completeness, double confidence, double consistency) {

    public static final double HEALTHY_THRESHOLD = 0.6;

    public boolean isHealthy() {
        return overall >= HEALTHY_THRESHOLD;
    }
}
