package com.smart.tutor.decisioncontext.health;

import com.smart.tutor.decisioncontext.DecisionContext;
import com.smart.tutor.decisioncontext.DecisionReason;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Context Health Service (Chapter 9A production hardening -- Context
 * Health Engine).
 *
 * "Calculate Context Health Score. Detect missing / inconsistent / stale
 * / invalid / conflicting context." The one class that turns {@link
 * ContextCompleteness} and {@link ContextIntegrityValidator}'s raw
 * findings into the four component scores plus an overall score, and
 * into the plain warning/recommendation strings a caller can surface
 * directly. Read-only and side-effect-free -- like {@link
 * com.smart.tutor.decisioncontext.DecisionValidator}, this never repairs
 * or rejects a DecisionContext, it only reports on it; {@code
 * DecisionContextPipeline} decides what to do with a low score.
 *
 * <p><b>Weighting rationale</b> (overall = 0.35*completeness + 0.30*integrity
 * + 0.15*freshness + 0.20*reliability): completeness and integrity carry
 * the most weight because they describe what Chapter 9B would actually be
 * reasoning with; freshness is weighted lightly since a context can be
 * perfectly usable a few minutes stale; reliability (prediction
 * confidence) matters but is already partially reflected in
 * DecisionValidator's own LOW_CONFIDENCE finding, so it is not
 * double-counted as heavily here.
 */
@Service
public class ContextHealthService {

    private static final double W_COMPLETENESS = 0.35;
    private static final double W_INTEGRITY = 0.30;
    private static final double W_FRESHNESS = 0.15;
    private static final double W_RELIABILITY = 0.20;

    private final ContextIntegrityValidator integrityValidator;
    private final long staleThresholdMinutes;

    public ContextHealthService(ContextIntegrityValidator integrityValidator,
                                 @Value("${decision.stale-context-threshold-minutes:30}") long staleThresholdMinutes) {
        this.integrityValidator = integrityValidator;
        this.staleThresholdMinutes = staleThresholdMinutes;
    }

    public ContextHealthReport evaluate(DecisionContext context) {
        ContextCompleteness completeness = ContextCompleteness.of(context);
        List<DecisionReason> integrityFindings = integrityValidator.checkIntegrity(context);

        double completenessScore = completeness.completenessRatio();
        double integrityScore = integrityScore(integrityFindings);
        double freshnessScore = freshnessScore(context);
        double reliabilityScore = reliabilityScore(context, completenessScore, integrityFindings);

        double overall = W_COMPLETENESS * completenessScore + W_INTEGRITY * integrityScore
                + W_FRESHNESS * freshnessScore + W_RELIABILITY * reliabilityScore;

        ContextHealthScore score = new ContextHealthScore(round(overall), round(completenessScore),
                round(integrityScore), round(freshnessScore), round(reliabilityScore));

        List<String> warnings = buildWarnings(completeness, integrityFindings);
        List<String> recommendations = buildRecommendations(score, completeness, integrityFindings);

        String contextId = context.getMetadata() == null ? null : context.getMetadata().getContextId();
        return new ContextHealthReport(contextId, context.getStudentId(), score, completeness,
                integrityFindings, warnings, recommendations, LocalDateTime.now());
    }

    /** 1.0 minus a penalty per finding: 0.34 per CRITICAL, 0.10 per WARNING, floored at 0.0.
     * A single critical integrity problem (e.g. mismatched concept ids) should dominate the
     * score the way a single missing-prediction finding dominates DecisionValidator's
     * valid/invalid verdict. */
    private double integrityScore(List<DecisionReason> findings) {
        double penalty = 0.0;
        for (DecisionReason finding : findings) {
            penalty += finding.severity() == DecisionReason.Severity.CRITICAL ? 0.34 : 0.10;
        }
        return Math.max(0.0, 1.0 - penalty);
    }

    /** Linear decay from 1.0 at age=0 to 0.0 at age>=2x the staleness threshold; context is
     * fully stale (0.0) well before it would be forcibly rebuilt, so a caller sees the decline
     * coming rather than a cliff-edge drop straight to zero at the threshold itself. */
    private double freshnessScore(DecisionContext context) {
        if (context.getCurrentTimestamp() == null) return 0.0;
        long minutesOld = Duration.between(context.getCurrentTimestamp(), LocalDateTime.now()).toMinutes();
        if (minutesOld <= 0) return 1.0;
        double ratio = (double) minutesOld / (staleThresholdMinutes * 2.0);
        return Math.max(0.0, 1.0 - ratio);
    }

    /** Blend of prediction confidence, completeness, and integrity -- "can this context be
     * relied on," which is broader than confidence alone (a fully-confident prediction sitting
     * inside an otherwise-empty context is not, on the whole, reliable). */
    private double reliabilityScore(DecisionContext context, double completenessScore, List<DecisionReason> integrityFindings) {
        double confidence = context.getPrediction() == null ? 0.0 : clampUnit(context.getPredictionConfidence());
        boolean hasCriticalIntegrity = integrityFindings.stream().anyMatch(f -> f.severity() == DecisionReason.Severity.CRITICAL);
        double integrityFactor = hasCriticalIntegrity ? 0.5 : 1.0;
        return ((confidence * 0.6) + (completenessScore * 0.4)) * integrityFactor;
    }

    private List<String> buildWarnings(ContextCompleteness completeness, List<DecisionReason> integrityFindings) {
        List<String> warnings = new ArrayList<>();
        for (String missing : completeness.missingComponents()) {
            warnings.add("Missing context component: " + missing);
        }
        for (DecisionReason finding : integrityFindings) {
            warnings.add("[" + finding.severity() + "] " + finding.code() + ": " + finding.message());
        }
        return List.copyOf(warnings);
    }

    private List<String> buildRecommendations(ContextHealthScore score, ContextCompleteness completeness,
                                               List<DecisionReason> integrityFindings) {
        List<String> recommendations = new ArrayList<>();
        if (completeness.completenessRatio() < 1.0) {
            recommendations.add("Backfill missing components before relying on this context for high-stakes decisions: "
                    + String.join(", ", completeness.missingComponents()) + ".");
        }
        if (integrityFindings.stream().anyMatch(f -> f.severity() == DecisionReason.Severity.CRITICAL)) {
            recommendations.add("Rebuild this DecisionContext -- one or more integrity findings are CRITICAL.");
        }
        if (score.freshness() < 0.5) {
            recommendations.add("Context is stale; request a fresh build rather than reusing a cached copy.");
        }
        if (score.reliability() < 0.5) {
            recommendations.add("Prediction confidence and/or completeness are low; treat downstream conclusions cautiously.");
        }
        if (recommendations.isEmpty()) {
            recommendations.add("No action needed -- context health is within normal range.");
        }
        return List.copyOf(recommendations);
    }

    private double clampUnit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
