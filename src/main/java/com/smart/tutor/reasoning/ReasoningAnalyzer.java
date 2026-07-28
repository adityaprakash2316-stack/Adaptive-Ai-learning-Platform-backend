package com.smart.tutor.reasoning;

import org.springframework.stereotype.Component;

/**
 * Reasoning Analyzer (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * "Analyzes DecisionContext. Extracts meaningful understanding." The
 * one class that turns a {@link ReasoningContext} into a {@link
 * ReasoningProfile} -- every formula below is a plain numeric/categorical
 * reading, never a recommendation, matching the chapter brief's "the
 * engine should only ANALYZE. Do NOT recommend actions." boundary.
 * Pure and side-effect-free: same input always produces the same
 * output, no I/O, no mutation -- safe to call concurrently from
 * multiple {@link ReasoningEngine} invocations.
 *
 * <p><b>Modeling note</b>: several DecisionContext fields ("trend"-named
 * fields sourced from StudentLearningProfile -- masteryTrend,
 * confidenceGrowth, reasoningGrowth, improvementIndex) are treated here
 * as signed deltas roughly in the [-1, 1] range and re-expressed on a
 * 0.0-1.0 "positivity" scale via {@code (v + 1) / 2}; "score"-named
 * fields (retentionScore, consistencyScore, hintDependency,
 * studyFrequency) are treated as already 0.0-1.0. This chapter's brief
 * does not mandate specific formulas for any of the twelve readings it
 * asks the engine to determine, so each one is documented individually
 * below rather than left as an unexplained number -- the same
 * "documented, not chapter-brief-mandated" convention Chapter 9A's
 * DecisionContextFactory already uses for its own composite fields.
 */
@Component
public class ReasoningAnalyzer {

    private static final double NEUTRAL = 0.5;

    public ReasoningProfile analyze(ReasoningContext rc) {
        double learningConsistency = clampUnit(rc.consistencyScore(), NEUTRAL);
        double reasoningStability = signedToUnit(rc.reasoningGrowth(), NEUTRAL);
        double confidenceStability = signedToUnit(rc.confidenceGrowth(), NEUTRAL);
        double learningStability = average(learningConsistency, reasoningStability, confidenceStability);

        double learningMomentum = average(
                signedToUnit(rc.masteryTrend(), NEUTRAL),
                signedToUnit(rc.improvementIndex(), NEUTRAL));

        double hintDependency = clampUnit(rc.hintDependency(), NEUTRAL);
        double attentionQuality = clampUnit(1.0 - hintDependency, NEUTRAL) * 0.7 + learningConsistency * 0.3;

        double memoryUtilization = rc.hasMemoryContext()
                ? clampUnit(rc.retentionScore(), NEUTRAL)
                : 0.0;

        double currentCognitiveLoad = clampUnit(
                0.5 * hintDependency
                        + 0.25 * ratio(rc.hintLevel(), 3)
                        + 0.25 * ratio(rc.attemptCount(), 5),
                NEUTRAL);

        double prerequisiteComponent = !rc.knowledgeGraphPresent() ? 0.0 : (rc.prerequisitesSatisfied() ? 1.0 : 0.3);
        double masteryComponent = clampUnit(rc.masteryScore(), NEUTRAL);

        double knowledgeReadiness = average(prerequisiteComponent, masteryComponent);
        double conceptReadiness = rc.currentConceptId() == null
                ? 0.0
                : (prerequisiteComponent * 0.6) + (masteryComponent * 0.4);

        double cognitiveReadiness = average(attentionQuality, 1.0 - currentCognitiveLoad,
                knowledgeReadiness, confidenceStability);

        ReasoningProfile.LearningState state = deriveLearningState(rc);
        ReasoningProfile.MemoryStatus memoryStatus = deriveMemoryStatus(rc, memoryUtilization);

        return new ReasoningProfile(state, round(learningStability), round(learningConsistency),
                round(reasoningStability), round(confidenceStability), round(knowledgeReadiness),
                round(cognitiveReadiness), round(learningMomentum), round(attentionQuality),
                round(memoryUtilization), round(currentCognitiveLoad), round(conceptReadiness), memoryStatus);
    }

    /** "Current Learning State" -- EARLY_STAGE when there simply isn't enough history yet
     * (no mastery, trend, or consistency signal at all); STRUGGLING takes priority over a
     * positive/negative trend read when mastery is low and hint dependency is high, since that
     * combination is a stronger signal than a short-term trend; otherwise falls back to reading
     * masteryTrend's direction, with a small dead zone around zero treated as STABLE rather than
     * over-reporting noise as IMPROVING/DECLINING. */
    private ReasoningProfile.LearningState deriveLearningState(ReasoningContext rc) {
        if (rc.masteryScore() == null && rc.masteryTrend() == null && rc.consistencyScore() == null) {
            return ReasoningProfile.LearningState.EARLY_STAGE;
        }
        boolean lowMastery = rc.masteryScore() != null && rc.masteryScore() < 0.4;
        boolean highHintDependency = rc.hintDependency() != null && rc.hintDependency() > 0.6;
        if (lowMastery && highHintDependency) {
            return ReasoningProfile.LearningState.STRUGGLING;
        }
        if (rc.masteryTrend() != null) {
            if (rc.masteryTrend() > 0.15) return ReasoningProfile.LearningState.IMPROVING;
            if (rc.masteryTrend() < -0.15) return ReasoningProfile.LearningState.DECLINING;
        }
        return ReasoningProfile.LearningState.STABLE;
    }

    private ReasoningProfile.MemoryStatus deriveMemoryStatus(ReasoningContext rc, double memoryUtilization) {
        if (!rc.hasMemoryContext()) return ReasoningProfile.MemoryStatus.UNKNOWN;
        if (memoryUtilization < 0.34) return ReasoningProfile.MemoryStatus.WEAK;
        if (memoryUtilization < 0.67) return ReasoningProfile.MemoryStatus.MODERATE;
        return ReasoningProfile.MemoryStatus.STRONG;
    }

    private double clampUnit(Double v, double fallback) {
        if (v == null) return fallback;
        return Math.max(0.0, Math.min(1.0, v));
    }

    private double signedToUnit(Double v, double fallback) {
        if (v == null) return fallback;
        double mapped = (v + 1.0) / 2.0;
        return Math.max(0.0, Math.min(1.0, mapped));
    }

    private double ratio(int value, int cap) {
        if (cap <= 0) return 0.0;
        return Math.max(0.0, Math.min(1.0, (double) value / cap));
    }

    private double average(double... values) {
        double sum = 0.0;
        for (double v : values) sum += v;
        return values.length == 0 ? 0.0 : sum / values.length;
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
