package com.smart.tutor.diagnosis;
import java.time.LocalDateTime;
/**
 * Learning Diagnosis Result (Chapter 9C -- Learning Diagnosis Engine).
 *
 * The one and only output of this chapter, per the brief's explicit
 * "The output of this chapter must ONLY be LearningDiagnosis." Exactly
 * the fields the brief's "THE ENGINE SHOULD PRODUCE" section lists --
 * Diagnosis ID, Diagnosis Confidence, Learning Style, Knowledge
 * Readiness, Learning Foundation, Retention Status, Reasoning Ability,
 * Learning Stability, Learning Momentum, Motivation, Cognitive Load,
 * Teacher Summary, Diagnosis Explanation, Timestamp, Student ID,
 * Session ID -- plus the source {@code reasoningId} this diagnosis was
 * built from (so a caller can always trace a diagnosis back to the
 * exact ReasoningResult it came from) and the full {@link
 * LearningDiagnosisProfile} for any caller (Chapter 9D) that needs the
 * complete set of ten classifications, not just the eight the brief's
 * OUTPUT section flattens onto this record by name (Confidence Level is
 * intentionally not flattened here -- it lives on {@link
 * LearningDiagnosisProfile} alongside Learning Foundation, matching how
 * the brief's own OUTPUT list omits it too).
 *
 * Deliberately has no "strategy," "plan," "action," or "recommendation"
 * field, and never will -- adding one would turn this chapter into
 * Chapter 9D's Strategy Selection Engine. Chapter 9D consumes this
 * record as its own sole input, the same one-way relationship this
 * chapter has with ReasoningResult.
 */
public record LearningDiagnosisResult(
        String diagnosisId,
        Long studentId,
        Long sessionId,
        String reasoningId,
        LearningDiagnosisConfidence confidence,
        LearningDiagnosisProfile.LearningStyle learningStyle,
        LearningDiagnosisProfile.KnowledgeReadinessLevel knowledgeReadiness,
        LearningDiagnosisProfile.LearningFoundation learningFoundation,
        LearningDiagnosisProfile.RetentionStatus retentionStatus,
        LearningDiagnosisProfile.ReasoningAbility reasoningAbility,
        LearningDiagnosisProfile.LearningStabilityLevel learningStability,
        LearningDiagnosisProfile.LearningMomentumLevel learningMomentum,
        LearningDiagnosisProfile.MotivationLevel motivation,
        LearningDiagnosisProfile.CognitiveLoadLevel cognitiveLoad,
        LearningDiagnosisSummary teacherSummary,
        LearningDiagnosisExplanation diagnosisExplanation,
        LearningDiagnosisProfile profile,
        LocalDateTime timestamp
) {
}
