package com.smart.tutor.diagnosis;
import com.smart.tutor.reasoning.ReasoningProfile;
import com.smart.tutor.reasoning.ReasoningResult;
import java.time.LocalDateTime;
/**
 * Learning Diagnosis Context (Chapter 9C -- Learning Diagnosis Engine).
 *
 * A thin, read-only extraction of exactly the fields {@link
 * LearningDiagnosisAnalyzer} needs off a {@link ReasoningResult} --
 * nothing more. Same role {@code ReasoningContext} plays for {@code
 * DecisionContext} in Chapter 9B: this class exists so the analyzer's
 * method signature reads as "the readings this chapter's brief says to
 * classify" instead of "the whole ReasoningResult object graph," which
 * keeps the analyzer honest about the one input boundary the chapter
 * brief mandates -- "The engine receives ONLY ReasoningResult. Never
 * call Prediction Engine, Explainability Engine, DecisionContext,
 * Memory, Knowledge Graph directly." Every value here is copied out of
 * the ReasoningResult (and its embedded {@link ReasoningProfile}) at
 * construction time; this class never holds a live reference back into
 * ReasoningResult, so nothing downstream can be tempted to reach past
 * it to query Reasoning, DecisionContext, or anything further back in
 * the pipeline directly.
 */
public record LearningDiagnosisContext(
        String reasoningId,
        Long studentId,
        Long sessionId,
        String contextId,
        ReasoningProfile.LearningState currentLearningState,
        double learningStability,
        double learningConsistency,
        double reasoningStability,
        double confidenceStability,
        double knowledgeReadiness,
        double cognitiveReadiness,
        double conceptReadiness,
        double learningMomentum,
        double attentionQuality,
        double memoryUtilization,
        ReasoningProfile.MemoryStatus memoryStatus,
        double currentCognitiveLoad,
        double reasoningConfidenceOverall,
        boolean reasoningReliable,
        LocalDateTime generatedAt
) {
    /** The only construction path -- reads a ReasoningResult once, copies out what's needed
     * (including everything on its embedded ReasoningProfile), and holds no further reference
     * to it or to anything ReasoningResult was itself assembled from. */
    public static LearningDiagnosisContext from(ReasoningResult result) {
        ReasoningProfile profile = result.profile();
        return new LearningDiagnosisContext(
                result.reasoningId(),
                result.studentId(),
                result.sessionId(),
                result.contextId(),
                result.currentLearningState(),
                profile.learningStability(),
                profile.learningConsistency(),
                profile.reasoningStability(),
                profile.confidenceStability(),
                profile.knowledgeReadiness(),
                profile.cognitiveReadiness(),
                profile.conceptReadiness(),
                profile.learningMomentum(),
                profile.attentionQuality(),
                profile.memoryUtilization(),
                profile.memoryStatus(),
                profile.currentCognitiveLoad(),
                result.confidence().overall(),
                result.confidence().isReliable(),
                result.timestamp()
        );
    }
}
