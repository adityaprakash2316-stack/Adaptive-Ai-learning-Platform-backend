package com.smart.tutor.diagnosis;

import org.springframework.stereotype.Component;

/**
 * Learning Diagnosis Analyzer (Chapter 9C -- Learning Diagnosis Engine).
 *
 * "Evaluates ReasoningResult and classifies learning behaviour." The
 * one class that turns a {@link LearningDiagnosisContext} into a {@link
 * LearningDiagnosisProfile} -- every mapping below is a plain
 * classification, never a recommendation, matching the chapter brief's
 * "Diagnosis does NOT choose tutoring strategies" boundary. Pure and
 * side-effect-free: same input always produces the same output, no I/O,
 * no mutation -- safe to call concurrently from multiple {@link
 * LearningDiagnosisEngine} invocations.
 *
 * <p><b>Modeling note</b>: this chapter's brief does not mandate
 * specific thresholds for any of the ten classifications it asks for,
 * so each one is documented individually below rather than left as an
 * unexplained cutoff -- the same "documented, not chapter-brief-mandated"
 * convention {@code ReasoningAnalyzer} uses for its own composite
 * fields. Every numeric input here already lives on the 0.0-1.0 scale
 * {@code ReasoningAnalyzer} normalized it to, so this class applies
 * simple tertile-style cutoffs (roughly thirds) rather than
 * re-deriving its own scale.
 */
@Component
public class LearningDiagnosisAnalyzer {

    private static final double LOW_MID_CUT = 0.34;
    private static final double MID_HIGH_CUT = 0.67;

    public LearningDiagnosisProfile analyze(LearningDiagnosisContext dc) {
        LearningDiagnosisProfile.LearningFoundation foundation = deriveFoundation(dc);
        LearningDiagnosisProfile.KnowledgeReadinessLevel knowledgeReadiness = tertile(
                dc.knowledgeReadiness(),
                LearningDiagnosisProfile.KnowledgeReadinessLevel.LOW,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.MEDIUM,
                LearningDiagnosisProfile.KnowledgeReadinessLevel.HIGH);
        LearningDiagnosisProfile.RetentionStatus retention = deriveRetention(dc);
        LearningDiagnosisProfile.ReasoningAbility reasoningAbility = tertile(
                dc.reasoningStability(),
                LearningDiagnosisProfile.ReasoningAbility.WEAK,
                LearningDiagnosisProfile.ReasoningAbility.AVERAGE,
                LearningDiagnosisProfile.ReasoningAbility.STRONG);
        LearningDiagnosisProfile.ConfidenceLevel confidenceLevel = tertile(
                dc.confidenceStability(),
                LearningDiagnosisProfile.ConfidenceLevel.LOW,
                LearningDiagnosisProfile.ConfidenceLevel.MEDIUM,
                LearningDiagnosisProfile.ConfidenceLevel.HIGH);
        LearningDiagnosisProfile.MotivationLevel motivation = deriveMotivation(dc);
        LearningDiagnosisProfile.LearningMomentumLevel momentum = tertile(
                dc.learningMomentum(),
                LearningDiagnosisProfile.LearningMomentumLevel.DECLINING,
                LearningDiagnosisProfile.LearningMomentumLevel.STABLE,
                LearningDiagnosisProfile.LearningMomentumLevel.IMPROVING);
        LearningDiagnosisProfile.LearningStabilityLevel stability = tertile(
                dc.learningStability(),
                LearningDiagnosisProfile.LearningStabilityLevel.UNSTABLE,
                LearningDiagnosisProfile.LearningStabilityLevel.MODERATE,
                LearningDiagnosisProfile.LearningStabilityLevel.STABLE);
        LearningDiagnosisProfile.CognitiveLoadLevel cognitiveLoad = tertile(
                dc.currentCognitiveLoad(),
                LearningDiagnosisProfile.CognitiveLoadLevel.LOW,
                LearningDiagnosisProfile.CognitiveLoadLevel.MEDIUM,
                LearningDiagnosisProfile.CognitiveLoadLevel.HIGH);
        LearningDiagnosisProfile.LearningStyle learningStyle = deriveLearningStyle(dc);

        return new LearningDiagnosisProfile(learningStyle, foundation, knowledgeReadiness, retention,
                reasoningAbility, confidenceLevel, motivation, momentum, stability, cognitiveLoad);
    }

    /** "Learning Foundation" -- how solid the student's base knowledge is, read as the
     * average of knowledge readiness and learning consistency: a student can be ready for
     * what's next (high knowledgeReadiness) on an inconsistent foundation, or consistent but
     * not yet ready for new material, so foundation blends both rather than reusing either
     * number alone. */
    private LearningDiagnosisProfile.LearningFoundation deriveFoundation(LearningDiagnosisContext dc) {
        double score = (dc.knowledgeReadiness() + dc.learningConsistency()) / 2.0;
        return tertile(score,
                LearningDiagnosisProfile.LearningFoundation.WEAK,
                LearningDiagnosisProfile.LearningFoundation.MODERATE,
                LearningDiagnosisProfile.LearningFoundation.STRONG);
    }

    /** "Retention" -- when the upstream Reasoning Engine had no memory context at all
     * (MemoryStatus.UNKNOWN), memoryUtilization is a hard-coded 0.0 that would otherwise read
     * as POOR; that is a data-availability gap, not a retention finding, so UNKNOWN status
     * falls back to AVERAGE (a neutral, non-alarming default) instead of POOR. Every other
     * status reads memoryUtilization directly on the same tertile scale everything else uses. */
    private LearningDiagnosisProfile.RetentionStatus deriveRetention(LearningDiagnosisContext dc) {
        if (dc.memoryStatus() == com.smart.tutor.reasoning.ReasoningProfile.MemoryStatus.UNKNOWN) {
            return LearningDiagnosisProfile.RetentionStatus.AVERAGE;
        }
        return tertile(dc.memoryUtilization(),
                LearningDiagnosisProfile.RetentionStatus.POOR,
                LearningDiagnosisProfile.RetentionStatus.AVERAGE,
                LearningDiagnosisProfile.RetentionStatus.EXCELLENT);
    }

    /** "Motivation" -- ReasoningResult carries no direct motivation signal (no session
     * opt-in rate, no voluntary practice count), so this reading is a documented heuristic:
     * the average of learning momentum (is engagement trending up) and attention quality (is
     * engagement, while it happens, focused) stands in for motivation until a real behavioral
     * motivation signal exists upstream. Flagged here, not silently assumed, the same way
     * LearningStyle's heuristic is flagged on LearningDiagnosisProfile. */
    private LearningDiagnosisProfile.MotivationLevel deriveMotivation(LearningDiagnosisContext dc) {
        double score = (dc.learningMomentum() + dc.attentionQuality()) / 2.0;
        return tertile(score,
                LearningDiagnosisProfile.MotivationLevel.LOW,
                LearningDiagnosisProfile.MotivationLevel.MEDIUM,
                LearningDiagnosisProfile.MotivationLevel.HIGH);
    }

    /** "Learning Style" -- see {@link LearningDiagnosisProfile.LearningStyle}'s javadoc for
     * why this is the coarsest inference in this profile. Two decisions, in order: (1) low
     * attention quality combined with high cognitive load reads as KINESTHETIC (a student
     * struggling to stay focused through passive review typically needs hands-on practice
     * rather than more reading); (2) otherwise, the gap between conceptReadiness (readiness
     * for the specific concept in play) and knowledgeReadiness (general prerequisite
     * readiness) decides CODE_ORIENTED (concept-level readiness outpacing general readiness --
     * applied practice is carrying the student ahead of general theory) vs. THEORY_ORIENTED
     * (the reverse); a near-zero gap with high overall readiness reads as READING, and a
     * near-zero gap with low overall readiness reads as VISUAL, leaving AUDITORY unreachable
     * by this heuristic today since no upstream signal distinguishes it from READING. */
    private LearningDiagnosisProfile.LearningStyle deriveLearningStyle(LearningDiagnosisContext dc) {
        if (dc.attentionQuality() < LOW_MID_CUT && dc.currentCognitiveLoad() > MID_HIGH_CUT) {
            return LearningDiagnosisProfile.LearningStyle.KINESTHETIC;
        }
        double gap = dc.conceptReadiness() - dc.knowledgeReadiness();
        if (gap > 0.15) {
            return LearningDiagnosisProfile.LearningStyle.CODE_ORIENTED;
        }
        if (gap < -0.15) {
            return LearningDiagnosisProfile.LearningStyle.THEORY_ORIENTED;
        }
        double overallReadiness = (dc.conceptReadiness() + dc.knowledgeReadiness()) / 2.0;
        return overallReadiness >= MID_HIGH_CUT
                ? LearningDiagnosisProfile.LearningStyle.READING
                : LearningDiagnosisProfile.LearningStyle.VISUAL;
    }

    private <T> T tertile(double value, T low, T mid, T high) {
        if (value < LOW_MID_CUT) return low;
        if (value < MID_HIGH_CUT) return mid;
        return high;
    }
}
