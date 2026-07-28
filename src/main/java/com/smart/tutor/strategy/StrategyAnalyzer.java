package com.smart.tutor.strategy;
import org.springframework.stereotype.Component;
import java.util.List;
/**
 * Strategy Analyzer (Chapter 9D -- Strategy Selection Engine).
 *
 * "Evaluates the diagnosis. Determines candidate teaching strategies."
 * The one class that turns a {@link StrategyContext} plus every
 * registered {@link TeachingStrategy} bean into a {@link
 * StrategyProfile} -- calling each candidate's own {@link
 * TeachingStrategy#score} once and layering the two diagnosis-wide
 * evaluation criteria every candidate shares equally ("Confidence,"
 * "Consistency" from the chapter brief's evaluation-criteria list) on
 * top, via {@link StrategyScore}. Pure and side-effect-free: same
 * inputs always produce the same output, no I/O, no mutation, safe to
 * call concurrently.
 *
 * <p>Contains no strategy-specific logic of its own and no {@code
 * switch}/if-else over {@link StrategyType} -- every strategy-specific
 * judgment (does this fit a visual learner, a student with high
 * cognitive load, etc.) lives entirely inside that strategy's own
 * {@link TeachingStrategy} implementation. This class only applies the
 * same confidence/consistency blend uniformly across whatever
 * candidates it is given, which is what lets new strategies be added by
 * registering a new {@code @Component} bean with no change here.
 *
 * <p><b>Weighting rationale</b> (overall = 0.6*diagnosisFit +
 * 0.25*confidenceFactor + 0.15*consistencyFactor): the strategy's own
 * fit against the student's diagnosis is the dominant signal, since
 * that is what actually distinguishes one candidate from another;
 * confidence and consistency are diagnosis-wide modifiers that pull
 * every candidate's score in the same direction rather than
 * differentiating between them, so they are weighted lower and in that
 * relative order (an unreliable diagnosis is a bigger concern than a
 * merely inconsistent one).
 */
@Component
public class StrategyAnalyzer {
    private static final double W_FIT = 0.6;
    private static final double W_CONFIDENCE = 0.25;
    private static final double W_CONSISTENCY = 0.15;
    public StrategyProfile analyze(StrategyContext context, List<TeachingStrategy> candidates) {
        List<StrategyEvaluation> evaluations = candidates.stream()
                .map(candidate -> evaluate(candidate, context))
                .toList();
        return new StrategyProfile(evaluations);
    }
    private StrategyEvaluation evaluate(TeachingStrategy candidate, StrategyContext context) {
        double diagnosisFit = clampUnit(candidate.score(context));
        double confidenceFactor = clampUnit(context.diagnosisConfidenceOverall());
        double consistencyFactor = clampUnit(context.classificationConsistency());
        double overall = W_FIT * diagnosisFit + W_CONFIDENCE * confidenceFactor + W_CONSISTENCY * consistencyFactor;
        StrategyScore score = new StrategyScore(round(overall), round(diagnosisFit), round(confidenceFactor), round(consistencyFactor));
        return new StrategyEvaluation(candidate.type(), score, candidate.rationale(context));
    }
    private double clampUnit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
