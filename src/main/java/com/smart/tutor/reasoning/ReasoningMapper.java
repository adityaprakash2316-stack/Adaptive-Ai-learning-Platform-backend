package com.smart.tutor.reasoning;

import com.smart.tutor.reasoning.dto.ReasoningDTO;
import org.springframework.stereotype.Component;

/**
 * Reasoning Mapper (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * Flattens a {@link ReasoningResult} into a {@link ReasoningDTO} for the
 * API layer -- same Mapper Pattern role {@code DecisionContextMapper}
 * plays in Chapter 9A. Contains no logic beyond field-by-field
 * flattening; every value it copies was already computed by {@link
 * ReasoningAnalyzer}/{@link ReasoningFactory}.
 */
@Component
public class ReasoningMapper {
    public ReasoningDTO toDto(ReasoningResult result) {
        ReasoningDTO dto = new ReasoningDTO();
        dto.setReasoningId(result.reasoningId());
        dto.setStudentId(result.studentId());
        dto.setSessionId(result.sessionId());
        dto.setContextId(result.contextId());
        dto.setHeadline(result.summary().headline());
        dto.setHighlights(result.summary().highlights());
        dto.setConfidenceOverall(result.confidence().overall());
        dto.setDataCompleteness(result.confidence().dataCompleteness());
        dto.setSignalConsistency(result.confidence().signalConsistency());
        dto.setPredictionReliability(result.confidence().predictionReliability());
        dto.setCurrentLearningState(result.currentLearningState().name());
        dto.setLearningStability(result.learningStability());
        dto.setKnowledgeReadiness(result.knowledgeReadiness());
        dto.setCognitiveReadiness(result.cognitiveReadiness());
        dto.setMemoryStatus(result.memoryStatus().name());
        ReasoningProfile profile = result.profile();
        dto.setLearningConsistency(profile.learningConsistency());
        dto.setReasoningStability(profile.reasoningStability());
        dto.setConfidenceStability(profile.confidenceStability());
        dto.setLearningMomentum(profile.learningMomentum());
        dto.setAttentionQuality(profile.attentionQuality());
        dto.setMemoryUtilization(profile.memoryUtilization());
        dto.setCurrentCognitiveLoad(profile.currentCognitiveLoad());
        dto.setConceptReadiness(profile.conceptReadiness());
        dto.setTimestamp(result.timestamp());
        return dto;
    }
}
