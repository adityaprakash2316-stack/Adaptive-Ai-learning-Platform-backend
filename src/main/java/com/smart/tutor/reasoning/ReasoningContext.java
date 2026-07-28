package com.smart.tutor.reasoning;

import com.smart.tutor.decisioncontext.DecisionContext;

/**
 * Reasoning Context (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * A thin, read-only extraction of exactly the fields {@link
 * ReasoningAnalyzer} needs off a {@link DecisionContext} -- nothing
 * more. This is deliberately NOT a second copy of DecisionContext's
 * data; it exists so ReasoningAnalyzer's method signatures read as "the
 * eleven signals this chapter's brief says to analyze" instead of "the
 * whole DecisionContext object graph," which keeps the analyzer honest
 * about the one input boundary the chapter brief mandates: "ReasoningEngine
 * receives ONLY DecisionContext. Never query Prediction Engine,
 * Explainability Engine, Memory, Knowledge Graph, Learning Profile
 * directly." Every value here is copied out of the DecisionContext at
 * construction time -- ReasoningContext never holds a live reference
 * back into Prediction/Explainability/Memory/KnowledgeGraph/LearningProfile
 * objects, so nothing downstream can be tempted to reach past this class
 * to query one of those modules directly.
 */
public record ReasoningContext(
        String contextId,
        Long studentId,
        Long sessionId,
        Double masteryScore,
        Double predictionConfidence,
        boolean hasExplanation,
        boolean hasLearningProfile,
        Double learningVelocity,
        Double retentionScore,
        Double confidenceGrowth,
        Double reasoningGrowth,
        Double hintDependency,
        Double improvementIndex,
        Double masteryTrend,
        Double consistencyScore,
        Double studyFrequency,
        boolean hasMemoryContext,
        boolean knowledgeGraphPresent,
        boolean prerequisitesSatisfied,
        Long currentConceptId,
        String currentDifficulty,
        int behaviorTimelineSize,
        int featureSummarySize,
        int hintLevel,
        int attemptCount,
        java.time.LocalDateTime generatedAt
) {
    /** The only construction path -- reads a DecisionContext once, copies out what's needed,
     * and holds no further reference to it or to any module it was assembled from. */
    public static ReasoningContext from(DecisionContext context) {
        var kg = context.getKnowledgeGraph();
        boolean knowledgeGraphPresent = kg != null && !isEmptyKnowledgeGraph(kg);
        var session = context.getSession();
        var prediction = context.getPrediction();
        return new ReasoningContext(
                context.getMetadata() == null ? null : context.getMetadata().getContextId(),
                context.getStudentId(),
                session == null ? null : session.sessionId(),
                prediction == null ? null : prediction.getMastery(),
                context.getPrediction() == null ? null : context.getPredictionConfidence(),
                context.getExplanation() != null,
                context.getLearningProfile() != null,
                context.getLearningVelocity(),
                context.getRetentionScore(),
                context.getConfidenceGrowth(),
                context.getReasoningGrowth(),
                context.getHintDependency(),
                context.getImprovementIndex(),
                context.getMasteryTrend(),
                context.getConsistencyScore(),
                context.getStudyFrequency(),
                context.getMemoryContext() != null,
                knowledgeGraphPresent,
                knowledgeGraphPresent && kg.prerequisitesSatisfied(),
                kg == null ? null : kg.currentConceptId(),
                context.getCurrentDifficulty(),
                context.getBehaviorTimeline() == null ? 0 : context.getBehaviorTimeline().size(),
                context.getFeatureSummary() == null ? 0 : context.getFeatureSummary().size(),
                session == null ? 0 : session.hintLevel(),
                session == null ? 0 : session.attemptCount(),
                context.getCurrentTimestamp()
        );
    }

    private static boolean isEmptyKnowledgeGraph(com.smart.tutor.decisioncontext.KnowledgeGraphSummary kg) {
        return kg.currentConceptName() == null
                && kg.weakestUpstreamConcept() == null
                && (kg.recommendedStudyPath() == null || kg.recommendedStudyPath().isEmpty())
                && (kg.unlockedOnMastery() == null || kg.unlockedOnMastery().isEmpty());
    }
}
