package com.smart.tutor.decisioncontext;

/**
 * Decision Reason (Chapter 9A).
 *
 * A single, small "why" -- one validation finding, or one rule/policy
 * outcome -- expressed as a stable {@code code} plus a human-readable
 * {@code message}. Used by {@link DecisionValidator}'s report and by
 * {@code rule}/{@code policy} evaluation results so a caller (a log line,
 * an audit row, a future Chapter 9B trace) can match on {@code code}
 * without parsing free text, while {@code message} stays there for a
 * teacher-facing dashboard or a debugging session.
 *
 * Never itself a decision -- see this package's other classes' javadoc
 * on why: a DecisionReason says "prediction confidence is 0.42, below
 * the 0.6 policy floor," never "therefore show an easier question."
 */
public record DecisionReason(String code, String message, Severity severity) {

    public enum Severity { INFO, WARNING, CRITICAL }

    public boolean isWarning() {
        return severity == Severity.WARNING;
    }

    public static DecisionReason info(String code, String message) {
        return new DecisionReason(code, message, Severity.INFO);
    }

    public static DecisionReason warning(String code, String message) {
        return new DecisionReason(code, message, Severity.WARNING);
    }

    public static DecisionReason critical(String code, String message) {
        return new DecisionReason(code, message, Severity.CRITICAL);
    }
}
