package com.smart.tutor.feedback;
import com.smart.tutor.decisioncontext.DecisionReason;
import java.util.List;
/**
 * Feedback Explanation (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>The itemized "why" behind one {@link FeedbackResult} -- one {@code DecisionReason} per
 * finding {@link FeedbackFactory} surfaced while assembling the feedback (e.g. {@code
 * FEEDBACK_GENERATED}, {@code FEEDBACK_LOW_DATA_COMPLETENESS}, {@code
 * FEEDBACK_SIGNAL_DISAGREEMENT}). Mirrors {@code ExecutionExplanation}'s shape exactly from
 * Chapter 9F, including the {@code DecisionReason} info/warning split a future {@code
 * FeedbackAuditService} will count against when writing a {@code FeedbackAudit} row.
 *
 * <p>Not currently attached to {@link FeedbackResult} -- the brief's OUTPUT section lists a fixed
 * field set that does not include it, mirroring how {@code InteractionResult} and {@code
 * LessonContent} both omit any reasoning trace of their own in Chapters 10C/10D. Retained as a
 * standalone value {@link FeedbackFactory} can hand to a future {@code FeedbackAuditService}
 * without widening {@link FeedbackResult} itself.
 *
 * <p><b>Note:</b> {@link #warningCount()} filters on {@link DecisionReason#severity()} ==
 * {@code WARNING} directly, rather than the {@code DecisionReason.isWarning()} accessor {@code
 * ExecutionExplanation} assumes in Chapter 9F -- that accessor does not exist on the real {@code
 * DecisionReason.java} shipped in Chapter 9A, so this class reads {@link
 * DecisionReason#severity()} instead of repeating the same unverified assumption.
 */
public record FeedbackExplanation(List<DecisionReason> findings) {
    public FeedbackExplanation {
        findings = findings == null ? List.of() : List.copyOf(findings);
    }
    public static FeedbackExplanation of(List<DecisionReason> findings) {
        return new FeedbackExplanation(findings);
    }
    public static FeedbackExplanation empty() {
        return new FeedbackExplanation(List.of());
    }
    public long warningCount() {
        return findings.stream().filter(reason -> reason.severity() == DecisionReason.Severity.WARNING).count();
    }
}
