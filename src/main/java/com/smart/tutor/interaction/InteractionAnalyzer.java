package com.smart.tutor.interaction;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Interaction Analyzer (Chapter 10D -- Student Interaction Engine).
 *
 * <p>"Analyzes the student's response" (chapter brief's RESPONSIBILITIES section). The only class
 * in this package that turns an {@link InteractionContext} into an {@link InteractionEvaluation}
 * -- a pure, deterministic, stateless function of the *structural* signals already sitting on
 * {@link InteractionContext} (response text presence, an optional expected-answer comparison,
 * response timing, attempt number, and an optional self-reported confidence value). It never
 * calls Prediction, Reasoning, or Learning Diagnosis, and never asks whether the student is
 * "improving" over time -- exactly the boundary the brief's IMPORTANT section draws ("Do NOT
 * perform Prediction... Do NOT perform Reasoning... Only evaluate the current tutoring
 * interaction").
 *
 * <p><b>Design assumption flagged for verification:</b> correctness comparison here is plain
 * case-insensitive string equality against {@link InteractionContext#expectedAnswer()} when one
 * is supplied -- not fuzzy matching, not semantic similarity, and never a call to an external
 * grading or reasoning component. When {@link InteractionContext#expectedAnswer()} is {@code
 * null} (an open-ended prompt with no single correct string), this analyzer cannot objectively
 * grade the response and defaults {@link InteractionEvaluation.CorrectnessLevel} to {@code
 * PARTIAL} whenever a non-blank response was actually given -- "partial understanding" being the
 * closest of the brief's four EVALUATE outcomes to "attempted, ungraded" -- the same
 * graceful-default posture {@code LessonManager#actionToLessonType}'s fallback took in Chapter
 * 10C.
 */
@Component
public class InteractionAnalyzer {

    /** Below this response time, in milliseconds, a response is treated as too fast to reflect
     * genuine engagement with the material, and {@link #engagementScore} is penalized. Flagged as
     * a documented default pending real interaction-timing data. */
    private static final long RUSHED_RESPONSE_THRESHOLD_MILLIS = 1500L;

    /** Above this response time, in milliseconds, a response is treated as disengaged rather than
     * merely thoughtful. Flagged as a documented default pending real interaction-timing data. */
    private static final long DISENGAGED_RESPONSE_THRESHOLD_MILLIS = 180_000L;

    /**
     * Runs the full evaluation for {@code context}: correctness, then every score named in the
     * brief's CALCULATE section, then the single rolled-up overall score. {@link
     * InteractionManager} is expected to call this exactly once per response, before advancing
     * {@link InteractionState}.
     */
    public InteractionEvaluation analyze(InteractionContext context) {
        Objects.requireNonNull(context, "context");

        InteractionEvaluation.CorrectnessLevel correctness = determineCorrectness(context);
        InteractionScore accuracy = accuracyScore(correctness);
        InteractionConfidence confidence = confidenceScore(context, correctness);
        InteractionScore engagement = engagementScore(context);
        InteractionScore participation = participationScore(context);
        InteractionScore completion = completionScore(context);
        InteractionScore overall = overallScore(accuracy, confidence, engagement, participation, completion);

        return new InteractionEvaluation(correctness, accuracy, confidence, engagement, participation, completion,
                overall);
    }

    /**
     * Builds the factor-by-factor {@link InteractionExplanation} behind an already-computed
     * {@code evaluation} -- kept as a second pass over {@code context} rather than folded into
     * {@link #analyze}, so a caller that only needs the evaluation (the common case) never pays
     * for string-building it will not use.
     */
    public InteractionExplanation explain(InteractionContext context, InteractionEvaluation evaluation) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(evaluation, "evaluation");

        List<String> reasons = new ArrayList<>();
        reasons.add(correctnessReason(context, evaluation.correctness()));
        reasons.add(confidenceReason(context, evaluation.confidence()));
        reasons.add(timingReason(context));
        if (context.attemptNumber() > 1) {
            reasons.add("Attempt number " + context.attemptNumber() + " on this step.");
        }
        if (context.interactionState().consecutiveIncorrect() >= 2
                && evaluation.correctness() != InteractionEvaluation.CorrectnessLevel.CORRECT) {
            reasons.add(context.interactionState().consecutiveIncorrect() + 1
                    + " consecutive non-correct responses.");
        }
        return InteractionExplanation.of(reasons);
    }

    private InteractionEvaluation.CorrectnessLevel determineCorrectness(InteractionContext context) {
        if (context.skipped() || context.responseText().isBlank()) {
            return InteractionEvaluation.CorrectnessLevel.SKIPPED;
        }
        if (context.expectedAnswer() == null || context.expectedAnswer().isBlank()) {
            return InteractionEvaluation.CorrectnessLevel.PARTIAL;
        }
        boolean matches = context.responseText().trim().equalsIgnoreCase(context.expectedAnswer().trim());
        return matches ? InteractionEvaluation.CorrectnessLevel.CORRECT
                : InteractionEvaluation.CorrectnessLevel.INCORRECT;
    }

    private InteractionScore accuracyScore(InteractionEvaluation.CorrectnessLevel correctness) {
        return switch (correctness) {
            case CORRECT -> InteractionScore.of(1.0);
            case PARTIAL -> InteractionScore.of(0.5);
            case INCORRECT -> InteractionScore.of(0.0);
            case SKIPPED -> InteractionScore.of(0.0);
        };
    }

    private InteractionConfidence confidenceScore(InteractionContext context,
                                                    InteractionEvaluation.CorrectnessLevel correctness) {
        if (context.selfReportedConfidence() != null) {
            return InteractionConfidence.selfReported(context.selfReportedConfidence());
        }
        if (correctness == InteractionEvaluation.CorrectnessLevel.SKIPPED) {
            return InteractionConfidence.inferred(0.0);
        }
        double timingComponent = isWithinThoughtfulWindow(context.responseTimeMillis()) ? 0.6 : 0.4;
        double correctnessComponent = correctness == InteractionEvaluation.CorrectnessLevel.CORRECT ? 0.3 : 0.0;
        return InteractionConfidence.inferred(timingComponent + correctnessComponent);
    }

    private InteractionScore engagementScore(InteractionContext context) {
        if (context.skipped()) {
            return InteractionScore.zero();
        }
        if (!isWithinThoughtfulWindow(context.responseTimeMillis())) {
            return InteractionScore.of(0.4);
        }
        return InteractionScore.of(0.9);
    }

    private InteractionScore participationScore(InteractionContext context) {
        return context.skipped() ? InteractionScore.zero() : InteractionScore.of(1.0);
    }

    private InteractionScore completionScore(InteractionContext context) {
        return context.skipped() || context.responseText().isBlank() ? InteractionScore.zero()
                : InteractionScore.of(1.0);
    }

    /**
     * Weighted roll-up of the five component scores into the brief's plain "Interaction Score".
     * Weights (accuracy 0.4, confidence 0.15, engagement 0.15, participation 0.15, completion
     * 0.15) are this chapter's own documented default, flagged for verification -- accuracy is
     * weighted highest since correctness is the single strongest signal EVALUATE names, the
     * remaining four are weighted equally as secondary engagement signals.
     */
    private InteractionScore overallScore(InteractionScore accuracy, InteractionConfidence confidence,
                                           InteractionScore engagement, InteractionScore participation,
                                           InteractionScore completion) {
        double weighted = accuracy.value() * 0.40
                + confidence.value() * 0.15
                + engagement.value() * 0.15
                + participation.value() * 0.15
                + completion.value() * 0.15;
        return InteractionScore.of(weighted);
    }

    private boolean isWithinThoughtfulWindow(long responseTimeMillis) {
        return responseTimeMillis >= RUSHED_RESPONSE_THRESHOLD_MILLIS
                && responseTimeMillis <= DISENGAGED_RESPONSE_THRESHOLD_MILLIS;
    }

    private String correctnessReason(InteractionContext context, InteractionEvaluation.CorrectnessLevel correctness) {
        return switch (correctness) {
            case CORRECT -> "Response matched the expected answer.";
            case INCORRECT -> "Response did not match the expected answer.";
            case PARTIAL -> "No single expected answer was available to grade against; treated as partial "
                    + "understanding.";
            case SKIPPED -> "No response was provided for this step.";
        };
    }

    private String confidenceReason(InteractionContext context, InteractionConfidence confidence) {
        return confidence.source() == InteractionConfidence.Source.SELF_REPORTED
                ? "Confidence was self-reported by the student."
                : "Confidence was inferred from response timing and correctness (no self-report supplied).";
    }

    private String timingReason(InteractionContext context) {
        if (context.skipped()) {
            return "No response timing to evaluate.";
        }
        if (context.responseTimeMillis() < RUSHED_RESPONSE_THRESHOLD_MILLIS) {
            return "Response was unusually fast (" + context.responseTimeMillis() + "ms).";
        }
        if (context.responseTimeMillis() > DISENGAGED_RESPONSE_THRESHOLD_MILLIS) {
            return "Response took unusually long (" + context.responseTimeMillis() + "ms).";
        }
        return "Response time was within the expected window.";
    }
}
