package com.smart.tutor.strategy;

import com.smart.tutor.diagnosis.LearningDiagnosisProfile;
import com.smart.tutor.diagnosis.LearningDiagnosisResult;

import java.time.LocalDateTime;

/**
 * Strategy Context (Chapter 9D -- Strategy Selection Engine).
 *
 * A thin, read-only extraction of exactly the fields {@link
 * TeachingStrategy} implementations and {@link StrategyAnalyzer} need
 * off a {@link LearningDiagnosisResult} -- the same "extraction, not
 * live reference" role {@code LearningDiagnosisContext} plays for
 * {@code ReasoningResult} in Chapter 9C. Every value here is copied out
 * at construction time; this class holds no reference back into
 * LearningDiagnosisResult, so nothing downstream can be tempted to
 * reach past it into Prediction Engine, Explainability Engine,
 * DecisionContext, Reasoning Engine, Memory, or Knowledge Graph
 * directly -- the chapter brief's "Everything comes through
 * LearningDiagnosis" boundary.
 *
 * <p><b>Evaluation-criteria coverage note</b>: the chapter brief's
 * "STRATEGY EVALUATION SHOULD CONSIDER" list includes three items with
 * no direct field on {@code LearningDiagnosisResult} -- Behavior
 * Patterns, Hint Dependency, and Consistency. Rather than reaching past
 * LearningDiagnosis to DecisionContext for the raw behaviorTimeline/
 * hintDependency values (which the brief explicitly forbids), those
 * three are read via the closest signal LearningDiagnosis already
 * carries, the same "documented heuristic proxy" approach Chapter 9C
 * itself uses for Learning Style and Motivation:
 * <ul>
 *   <li><b>Consistency</b> -- {@link #classificationConsistency()},
 *   LearningDiagnosisConfidence's own consistency reading.</li>
 *   <li><b>Behavior Patterns</b> -- {@code learningMomentum} +
 *   {@code learningStability} together (a trend plus how stable that
 *   trend is, over time, is what "behavior pattern" means at the
 *   granularity LearningDiagnosis exposes).</li>
 *   <li><b>Hint Dependency</b> -- {@code cognitiveLoad} (higher
 *   cognitive load is the closest available proxy for higher hint
 *   reliance; no direct hint-count signal exists on LearningDiagnosis).</li>
 * </ul>
 * Individual {@link TeachingStrategy} implementations are free to
 * combine these fields however their own strategy calls for.
 */
public record StrategyContext(
        String diagnosisId,
        Long studentId,
        Long sessionId,
        String reasoningId,
        LearningDiagnosisProfile.LearningStyle learningStyle,
        LearningDiagnosisProfile.KnowledgeReadinessLevel knowledgeReadiness,
        LearningDiagnosisProfile.LearningFoundation learningFoundation,
        LearningDiagnosisProfile.RetentionStatus retentionStatus,
        LearningDiagnosisProfile.ReasoningAbility reasoningAbility,
        LearningDiagnosisProfile.ConfidenceLevel confidenceLevel,
        LearningDiagnosisProfile.MotivationLevel motivationLevel,
        LearningDiagnosisProfile.LearningMomentumLevel learningMomentum,
        LearningDiagnosisProfile.LearningStabilityLevel learningStability,
        LearningDiagnosisProfile.CognitiveLoadLevel cognitiveLoad,
        double diagnosisConfidenceOverall,
        boolean diagnosisReliable,
        double classificationConsistency,
        LocalDateTime generatedAt
) {
    /** The only construction path -- reads a LearningDiagnosisResult once, copies out what's
     * needed (including everything on its embedded LearningDiagnosisProfile), and holds no
     * further reference to it or to anything LearningDiagnosisResult was itself assembled
     * from. */
    public static StrategyContext from(LearningDiagnosisResult result) {
        LearningDiagnosisProfile profile = result.profile();
        return new StrategyContext(
                result.diagnosisId(),
                result.studentId(),
                result.sessionId(),
                result.reasoningId(),
                profile.learningStyle(),
                profile.knowledgeReadiness(),
                profile.learningFoundation(),
                profile.retentionStatus(),
                profile.reasoningAbility(),
                profile.confidenceLevel(),
                profile.motivationLevel(),
                profile.learningMomentum(),
                profile.learningStability(),
                profile.cognitiveLoad(),
                result.confidence().overall(),
                result.confidence().isReliable(),
                result.confidence().classificationConsistency(),
                result.timestamp()
        );
    }
}
