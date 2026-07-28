package com.smart.tutor.diagnosis;
/**
 * Learning Diagnosis Profile (Chapter 9C -- Learning Diagnosis Engine).
 *
 * "Represents the student's current learning profile" -- ten plain
 * categorical readings, one enum per axis the chapter brief's "THE
 * ENGINE SHOULD IDENTIFY" section lists. Every field here is a label,
 * never a recommendation, matching this package's "diagnose, never
 * prescribe" boundary: this profile says what the student's learning
 * condition currently looks like, never what to do about it -- that is
 * Chapter 9D's job. {@link LearningDiagnosisAnalyzer} is the only
 * writer; this class holds no logic of its own, the same "plain data,
 * no behavior" role {@code ReasoningProfile} plays for Chapter 9B.
 *
 * <p>Deliberately holds only labels, not the numeric readings they were
 * derived from -- the numeric scores already have a canonical home on
 * {@code ReasoningProfile} (visible to any Chapter 9C caller via {@link
 * LearningDiagnosisContext} or, further upstream, {@code
 * ReasoningResult#profile()} itself). Duplicating them here as a second
 * copy would blur which type is the source of truth for a given number;
 * this profile only ever adds the vocabulary DecisionContext/Reasoning
 * do not have -- "is this weak or strong," not another way to ask "how
 * weak or strong, exactly."
 */
public record LearningDiagnosisProfile(
        LearningStyle learningStyle,
        LearningFoundation learningFoundation,
        KnowledgeReadinessLevel knowledgeReadiness,
        RetentionStatus retentionStatus,
        ReasoningAbility reasoningAbility,
        ConfidenceLevel confidenceLevel,
        MotivationLevel motivationLevel,
        LearningMomentumLevel learningMomentum,
        LearningStabilityLevel learningStability,
        CognitiveLoadLevel cognitiveLoad
) {
    /** No interaction-channel telemetry (video/audio/text/lab usage) exists anywhere
     * upstream of ReasoningResult yet, so this axis is necessarily the coarsest inference in
     * this profile. {@link LearningDiagnosisAnalyzer} derives it from the two available
     * proxies -- attention quality and the concept-readiness/knowledge-readiness gap -- and
     * documents the heuristic in full on that class. Revisit once Memory/Behavior events
     * carry real resource-type engagement data. */
    public enum LearningStyle {
        VISUAL,
        AUDITORY,
        READING,
        KINESTHETIC,
        CODE_ORIENTED,
        THEORY_ORIENTED
    }
    /** How solid the student's underlying base knowledge is -- distinct from {@link
     * KnowledgeReadinessLevel}, which asks "ready for what's next," not "how solid is what
     * came before." */
    public enum LearningFoundation {
        WEAK,
        MODERATE,
        STRONG
    }
    /** "Ready for what's next" -- a categorical read of {@code ReasoningProfile
     * #knowledgeReadiness()}. */
    public enum KnowledgeReadinessLevel {
        LOW,
        MEDIUM,
        HIGH
    }
    public enum RetentionStatus {
        POOR,
        AVERAGE,
        EXCELLENT
    }
    public enum ReasoningAbility {
        WEAK,
        AVERAGE,
        STRONG
    }
    /** The student's confidence as a learner -- distinct from {@link
     * LearningDiagnosisResult#confidence()}, which is this diagnosis's own confidence in
     * itself. Same distinction Chapter 9B draws between ReasoningConfidence and the
     * student-facing readings it derives. */
    public enum ConfidenceLevel {
        LOW,
        MEDIUM,
        HIGH
    }
    public enum MotivationLevel {
        LOW,
        MEDIUM,
        HIGH
    }
    public enum LearningMomentumLevel {
        DECLINING,
        STABLE,
        IMPROVING
    }
    public enum LearningStabilityLevel {
        UNSTABLE,
        MODERATE,
        STABLE
    }
    public enum CognitiveLoadLevel {
        LOW,
        MEDIUM,
        HIGH
    }
}
