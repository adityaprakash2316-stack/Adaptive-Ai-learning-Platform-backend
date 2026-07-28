package com.smart.tutor.mapper;

import com.smart.tutor.dto.BehaviorDTO;
import com.smart.tutor.model.StudentBehavior;
import org.springframework.stereotype.Component;

/**
 * Entity <-> DTO translation for StudentBehavior, kept as its own class
 * (Mapper Pattern) so BehaviorService and BehaviorController never touch
 * JPA entity getters/setters directly across the API boundary.
 */
@Component
public class BehaviorMapper {

    public BehaviorDTO toDto(StudentBehavior entity) {
        if (entity == null) return null;
        BehaviorDTO dto = new BehaviorDTO();
        dto.setId(entity.getId());
        dto.setStudentId(entity.getStudentId());
        dto.setSessionId(entity.getSessionId());
        dto.setConceptId(entity.getConceptId());
        dto.setTimestamp(entity.getTimestamp());
        dto.setSource(entity.getSource());
        dto.setAttemptCount(entity.getAttemptCount());
        dto.setHintLevel(entity.getHintLevel());
        dto.setQuizScore(entity.getQuizScore());
        dto.setVerificationScore(entity.getVerificationScore());
        dto.setMasteryScore(entity.getMasteryScore());
        dto.setDifficultyLevel(entity.getDifficultyLevel());
        dto.setTimeSpentSeconds(entity.getTimeSpentSeconds());
        dto.setReasoningLength(entity.getReasoningLength());
        dto.setConfidenceScore(entity.getConfidenceScore());
        dto.setShortcutProbability(entity.getShortcutProbability());
        dto.setLearningStyle(entity.getLearningStyle());
        dto.setBehaviorPrediction(entity.getBehaviorPrediction());
        dto.setDecisionTaken(entity.getDecisionTaken());
        dto.setNextRecommendation(entity.getNextRecommendation());
        dto.setResponseTime(entity.getResponseTime());
        dto.setTransferQuestionScore(entity.getTransferQuestionScore());
        dto.setMisconceptionDetected(entity.getMisconceptionDetected());
        return dto;
    }
}
