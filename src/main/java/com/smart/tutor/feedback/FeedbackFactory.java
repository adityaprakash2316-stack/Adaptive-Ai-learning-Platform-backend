package com.smart.tutor.feedback;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Feedback Factory (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>The single assembly call site {@link FeedbackResult}'s own docs forecast, mirroring {@code
 * InteractionFactory} exactly from Chapter 10D and {@code ExecutionFactory} from Chapter 9F:
 * assembles the final {@link FeedbackResult} from an already-decided {@link
 * FeedbackEngine.Outcome} and the {@link ReflectionContext} it was computed for. {@link
 * FeedbackService} is the only expected caller -- every other class in this package that needs a
 * {@link FeedbackResult} receives an already-built one. It's the only class in this package that
 * computes {@link FeedbackConfidence} and builds the {@link FeedbackExplanation} findings.
 *
 * <p>{@code feedbackId} is deliberately deterministic ({@code "feedback-" + tutorSessionId + "-"
 * + interactionId}) rather than a random UUID -- one feedback ID per evaluated interaction per
 * session, mirroring {@code InteractionFactory}'s own deterministic {@code interactionId} scheme
 * from Chapter 10D.
 */
@Component
public class FeedbackFactory {

    /** Below this response count, this session's own reflection is treated as based on too
     * little evidence to be fully confident in -- {@link #dataCompleteness} is capped below the
     * reliable threshold. Flagged as a documented default pending real session data. */
    private static final int MIN_RESPONSES_FOR_FULL_CONFIDENCE = 3;

    /**
     * Builds the {@link FeedbackResult} for one feedback generation pass.
     */
    public FeedbackResult build(ReflectionContext context, FeedbackEngine.Outcome outcome) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        String feedbackId = "feedback-" + context.tutorSessionId() + "-" + context.interactionId();
        FeedbackConfidence confidence = buildConfidence(context, outcome.profile());

        return FeedbackResult.of(
                feedbackId,
                outcome.generated().feedbackMessage(),
                outcome.generated().type(),
                outcome.summary(),
                outcome.generated().motivationMessage(),
                outcome.profile().strengths(),
                outcome.profile().improvementAreas(),
                outcome.generated().recommendation(),
                outcome.generated().sessionSummary(),
                confidence,
                context.studentId(),
                context.sessionId());
    }

    /** Also builds the {@link FeedbackExplanation} findings for a given generation -- a separate
     * call from {@link #build}, since {@link FeedbackExplanation} is not attached to {@link
     * FeedbackResult} itself (see its own class-level docs) and is only needed by a caller that
     * explicitly wants the itemized "why", such as a future {@code FeedbackAuditService}. */
    public FeedbackExplanation buildExplanation(ReflectionContext context, FeedbackEngine.Outcome outcome) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        List<DecisionReason> findings = new ArrayList<>();
        findings.add(DecisionReason.info("FEEDBACK_GENERATED",
                "Feedback generated for interaction " + context.interactionId() + " (type="
                        + outcome.generated().type() + ")."));

        if (context.responsesRecorded() < MIN_RESPONSES_FOR_FULL_CONFIDENCE) {
            findings.add(DecisionReason.warning("FEEDBACK_LOW_DATA_COMPLETENESS",
                    "Fewer than " + MIN_RESPONSES_FOR_FULL_CONFIDENCE + " responses recorded this session; "
                            + "feedback confidence is reduced."));
        }
        if (!signalsAgree(outcome.profile())) {
            findings.add(DecisionReason.warning("FEEDBACK_SIGNAL_DISAGREEMENT",
                    "Reflected signals for this session do not all point the same direction."));
        }
        return FeedbackExplanation.of(findings);
    }

    private FeedbackConfidence buildConfidence(ReflectionContext context, ReflectionProfile profile) {
        double dataCompleteness = context.responsesRecorded() >= MIN_RESPONSES_FOR_FULL_CONFIDENCE
                ? 1.0
                : context.responsesRecorded() / (double) MIN_RESPONSES_FOR_FULL_CONFIDENCE;
        double signalAgreement = signalsAgree(profile) ? 1.0 : 0.5;
        double overall = (dataCompleteness + signalAgreement) / 2.0;
        return new FeedbackConfidence(overall, dataCompleteness, signalAgreement);
    }

    /** Whether accuracy, confidence, and engagement all fall in the same qualitative band --
     * this factory's own documented signal-agreement check, pending a richer statistical measure
     * once real session data is available. */
    private boolean signalsAgree(ReflectionProfile profile) {
        String accuracyBand = profile.accuracy().band().name();
        String engagementBand = profile.engagement().band().name();
        String confidenceLevel = profile.confidence().level().name();
        return accuracyBand.equals(engagementBand) && accuracyBand.equals(confidenceLevel);
    }
}
