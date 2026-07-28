package com.smart.tutor.feedback;

import com.smart.tutor.interaction.InteractionEvaluation;
import com.smart.tutor.interaction.InteractionScore;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reflection Analyzer (Chapter 10E -- Feedback &amp; Reflection Engine).
 *
 * <p>"Analyzes the current tutoring session" (chapter brief's RESPONSIBILITIES section). The only
 * class in this package that turns a {@link ReflectionContext} into a {@link ReflectionProfile}
 * -- a pure, deterministic, stateless function of the structural signals already sitting on
 * {@link ReflectionContext} (this interaction's scores, this session's response count, and
 * lesson progress). It never calls Prediction, Reasoning, Learning Diagnosis, Strategy Selection,
 * Execution Planning, Memory, or the Knowledge Graph, and never asks whether the student is
 * "improving" across sessions -- exactly the boundary the brief's IMPORTANT section draws ("Do
 * NOT permanently update the student profile... Only provides high-quality educational feedback
 * and session reflection").
 *
 * <p><b>Design assumption flagged for verification:</b> {@link #currentSessionPerformance} is an
 * equally-weighted average of interaction score, accuracy, confidence, engagement, and
 * participation -- not a learned or calibrated weighting -- the same documented-default posture
 * {@code InteractionAnalyzer#overallScore}'s own weighting took in Chapter 10D. {@link
 * #bandFor(double)}'s five thresholds (0.25 / 0.45 / 0.65 / 0.85) are likewise this analyzer's own
 * documented default, pending real session data.
 */
@Component
public class ReflectionAnalyzer {

    private static final double STRUGGLING_UPPER_BOUND = 0.25;
    private static final double DEVELOPING_UPPER_BOUND = 0.45;
    private static final double PROGRESSING_UPPER_BOUND = 0.65;
    private static final double PROFICIENT_UPPER_BOUND = 0.85;

    /** Below this participation-proxy count, a session is treated as too early to call
     * "well-participated" for a strength finding. Flagged as a documented default. */
    private static final int LOW_PARTICIPATION_RESPONSE_COUNT = 2;

    /**
     * Runs the full reflection for {@code context}: the rolled-up {@link
     * ReflectionProfile#currentSessionPerformance()}, the {@link ReflectionState} band it falls
     * into, and the plain-language {@link ReflectionProfile#strengths()} / {@link
     * ReflectionProfile#improvementAreas()} findings. {@link FeedbackManager} is expected to call
     * this exactly once per feedback generation.
     */
    public ReflectionProfile analyze(ReflectionContext context) {
        Objects.requireNonNull(context, "context");

        double overall = currentSessionPerformance(context);
        ReflectionState state = bandFor(overall);
        List<String> strengths = deriveStrengths(context);
        List<String> improvementAreas = deriveImprovementAreas(context);

        return new ReflectionProfile(
                context.interactionScore(),
                context.accuracy(),
                context.confidence(),
                context.participation(),
                context.engagement(),
                context.responsesRecorded(),
                context.lessonProgressFraction(),
                overall,
                state,
                strengths,
                improvementAreas);
    }

    private double currentSessionPerformance(ReflectionContext context) {
        double sum = context.interactionScore().value()
                + context.accuracy().value()
                + context.confidence().value()
                + context.engagement().value()
                + context.participation().value();
        double average = sum / 5.0;
        return Math.max(0.0, Math.min(1.0, average));
    }

    private ReflectionState bandFor(double overall) {
        if (overall < STRUGGLING_UPPER_BOUND) {
            return ReflectionState.STRUGGLING;
        }
        if (overall < DEVELOPING_UPPER_BOUND) {
            return ReflectionState.DEVELOPING;
        }
        if (overall < PROGRESSING_UPPER_BOUND) {
            return ReflectionState.PROGRESSING;
        }
        if (overall < PROFICIENT_UPPER_BOUND) {
            return ReflectionState.PROFICIENT;
        }
        return ReflectionState.EXCELLING;
    }

    private List<String> deriveStrengths(ReflectionContext context) {
        List<String> strengths = new ArrayList<>();

        if (context.participation().band() == InteractionScore.ScoreBand.HIGH
                && context.responsesRecorded() > LOW_PARTICIPATION_RESPONSE_COUNT) {
            strengths.add("Strong participation");
        }
        if (context.accuracy().band() == InteractionScore.ScoreBand.HIGH) {
            strengths.add("Good conceptual understanding");
        }
        if (context.engagement().band() == InteractionScore.ScoreBand.HIGH) {
            strengths.add("Consistently engaged with the material");
        }
        if (context.confidence().level() == com.smart.tutor.interaction.InteractionConfidence.ConfidenceLevel.HIGH
                && context.correctness() == InteractionEvaluation.CorrectnessLevel.CORRECT) {
            strengths.add("Confident and accurate responses");
        }
        if (context.lessonProgressFraction() >= 0.75) {
            strengths.add("Making steady progress through the lesson");
        }
        return strengths;
    }

    private List<String> deriveImprovementAreas(ReflectionContext context) {
        List<String> improvementAreas = new ArrayList<>();

        if (context.correctness() == InteractionEvaluation.CorrectnessLevel.INCORRECT) {
            improvementAreas.add("Revisit the core concept behind this question before continuing");
        }
        if (context.correctness() == InteractionEvaluation.CorrectnessLevel.PARTIAL) {
            improvementAreas.add("Explain the reasoning steps more clearly to solidify understanding");
        }
        if (context.confidence().level() == com.smart.tutor.interaction.InteractionConfidence.ConfidenceLevel.LOW) {
            improvementAreas.add("Build confidence with additional low-stakes practice");
        }
        if (context.engagement().band() == InteractionScore.ScoreBand.LOW) {
            improvementAreas.add("Try to stay closely engaged with each step of the lesson");
        }
        if (context.accuracy().band() == InteractionScore.ScoreBand.LOW) {
            improvementAreas.add("Review the underlying fundamentals before attempting further practice");
        }
        return improvementAreas;
    }
}
