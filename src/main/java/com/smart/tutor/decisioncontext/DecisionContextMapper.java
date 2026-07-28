package com.smart.tutor.decisioncontext;

import com.smart.tutor.decisioncontext.dto.DecisionContextDTO;
import org.springframework.stereotype.Component;

/**
 * Decision Context Mapper (Chapter 9A).
 *
 * Entity/domain-object -&gt; DTO translation, the same Mapper Pattern
 * {@code FeatureStoreMapper} follows -- {@code DecisionContextService}
 * and {@code DecisionContextController} never build a {@link
 * DecisionContextDTO} by hand.
 */
@Component
public class DecisionContextMapper {

    /** cacheHit is passed explicitly rather than always read off {@code context.getMetadata()}
     * -- a cache hit is a fact about *this call*, not about the cached DecisionContext object
     * itself (which stays exactly as it was the moment it was built). See
     * DecisionContextService for where this distinction is made. */
    public DecisionContextDTO toDto(DecisionContext context, boolean cacheHit) {
        if (context == null) return null;

        DecisionContextDTO dto = new DecisionContextDTO();

        DecisionContextMetadata metadata = context.getMetadata();
        dto.setContextId(metadata == null ? null : metadata.getContextId());
        dto.setGeneratedAt(metadata == null ? null : metadata.getGeneratedAt());
        dto.setCacheHit(cacheHit);
        dto.setBuilderVersion(metadata == null ? null : metadata.getBuilderVersion());
        dto.setStudentId(context.getStudentId());

        SessionSnapshot session = context.getSession();
        dto.setSessionId(session == null ? null : session.sessionId());
        dto.setSessionStatus(session == null || session.status() == null ? null : session.status().name());
        dto.setHintLevel(session == null ? null : session.hintLevel());
        dto.setAttemptCount(session == null ? null : session.attemptCount());
        dto.setVerificationRound(session == null ? null : session.verificationRound());

        dto.setCurrentConceptId(context.getCurrentConcept() == null ? null : context.getCurrentConcept().getId());
        dto.setCurrentConceptName(context.getCurrentConcept() == null ? null : context.getCurrentConcept().getName());
        dto.setCurrentDifficulty(context.getCurrentDifficulty());

        if (context.getPrediction() != null) {
            dto.setPredictionRequestId(context.getPrediction().getRequestId());
            dto.setPredictionMastery(context.getPrediction().getMastery());
            dto.setPredictionConfidence(context.getPredictionConfidence());
            dto.setPredictionDifficulty(context.getPrediction().getDifficulty());
            dto.setPredictionFromCache(context.getPrediction().isFromCache());
        }

        dto.setExplanationPresent(context.getExplanation() != null);

        dto.setLearningVelocity(context.getLearningVelocity());
        dto.setRetentionScore(context.getRetentionScore());
        dto.setConfidenceGrowth(context.getConfidenceGrowth());
        dto.setReasoningGrowth(context.getReasoningGrowth());
        dto.setHintDependency(context.getHintDependency());
        dto.setImprovementIndex(context.getImprovementIndex());
        dto.setMasteryTrend(context.getMasteryTrend());
        dto.setConsistencyScore(context.getConsistencyScore());
        dto.setStudyFrequency(context.getStudyFrequency());

        KnowledgeGraphSummary kg = context.getKnowledgeGraph();
        dto.setKnowledgeGraphPrerequisitesSatisfied(kg != null && kg.prerequisitesSatisfied());
        dto.setKnowledgeGraphRecommendedPathSize(kg == null || kg.recommendedStudyPath() == null ? 0 : kg.recommendedStudyPath().size());
        dto.setKnowledgeGraphUnlockedConceptCount(kg == null || kg.unlockedOnMastery() == null ? 0 : kg.unlockedOnMastery().size());

        dto.setMemoryContextPresent(context.getMemoryContext() != null);
        dto.setBehaviorTimelineCount(context.getBehaviorTimeline() == null ? 0 : context.getBehaviorTimeline().size());

        dto.setFeatureSummary(context.getFeatureSummary());
        dto.setCurrentTimestamp(context.getCurrentTimestamp());
        dto.setSessionMetadata(context.getSessionMetadata());

        return dto;
    }
}
