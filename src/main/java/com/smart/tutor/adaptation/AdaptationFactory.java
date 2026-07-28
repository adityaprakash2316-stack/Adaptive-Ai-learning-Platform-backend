package com.smart.tutor.adaptation;

import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class AdaptationFactory {

    private static final int MIN_RESPONSES_FOR_FULL_CONFIDENCE = 3;

    public AdaptationResult build(AdaptationContext context, ContinuousAdaptationEngine.Outcome outcome) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        String adaptationId = "adaptation-" + context.tutorSessionId();

        return AdaptationResult.of(
                adaptationId,
                outcome.profileChanges(),
                outcome.memorySummary(),
                outcome.graphChanges(),
                outcome.timelineEntry(),
                outcome.featureUpdate(),
                outcome.summary(),
                context.studentId(),
                context.tutorSessionId());
    }

    public AdaptationExplanation buildExplanation(AdaptationContext context, ContinuousAdaptationEngine.Outcome outcome) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(outcome, "outcome");

        List<DecisionReason> findings = new ArrayList<>();
        findings.add(DecisionReason.info("ADAPTATION_APPLIED",
                "Long-term student state updated for tutor session " + context.tutorSessionId()
                        + " (state=" + outcome.profile().state() + ")."));

        if (context.responsesRecorded() < MIN_RESPONSES_FOR_FULL_CONFIDENCE) {
            findings.add(DecisionReason.warning("ADAPTATION_LOW_DATA_COMPLETENESS",
                    "Fewer than " + MIN_RESPONSES_FOR_FULL_CONFIDENCE + " responses recorded this session; "
                            + "adaptation is based on limited evidence."));
        }
        if (!signalsAgree(outcome.profile())) {
            findings.add(DecisionReason.warning("ADAPTATION_SIGNAL_DISAGREEMENT",
                    "Reflected session signals do not all point the same direction."));
        }
        return AdaptationExplanation.of(findings);
    }

    private boolean signalsAgree(AdaptationProfile profile) {
        double spread = Math.max(profile.accuracyValue(), Math.max(profile.engagementValue(), profile.confidenceValue()))
                - Math.min(profile.accuracyValue(), Math.min(profile.engagementValue(), profile.confidenceValue()));
        return spread <= 0.35;
    }
}
