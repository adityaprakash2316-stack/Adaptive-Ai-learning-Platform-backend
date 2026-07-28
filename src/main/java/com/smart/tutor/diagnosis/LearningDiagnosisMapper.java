package com.smart.tutor.diagnosis;
import com.smart.tutor.diagnosis.dto.LearningDiagnosisDTO;
import org.springframework.stereotype.Component;
/**
 * Learning Diagnosis Mapper (Chapter 9C -- Learning Diagnosis Engine).
 *
 * Flattens a {@link LearningDiagnosisResult} into a {@link
 * LearningDiagnosisDTO} for the API layer -- same Mapper Pattern role
 * {@code ReasoningMapper} plays in Chapter 9B. Contains no logic beyond
 * field-by-field flattening; every value it copies was already computed
 * by {@link LearningDiagnosisAnalyzer}/{@link LearningDiagnosisFactory}.
 * Confidence Level (from {@link LearningDiagnosisProfile}, not
 * flattened onto {@code LearningDiagnosisResult} itself) is pulled from
 * {@code result.profile()} here, the same place a caller reaching past
 * the DTO for the full profile would find it.
 */
@Component
public class LearningDiagnosisMapper {
    public LearningDiagnosisDTO toDto(LearningDiagnosisResult result) {
        LearningDiagnosisDTO dto = new LearningDiagnosisDTO();
        dto.setDiagnosisId(result.diagnosisId());
        dto.setStudentId(result.studentId());
        dto.setSessionId(result.sessionId());
        dto.setReasoningId(result.reasoningId());
        dto.setConfidenceOverall(result.confidence().overall());
        dto.setSourceReliability(result.confidence().sourceReliability());
        dto.setClassificationConsistency(result.confidence().classificationConsistency());
        dto.setLearningStyle(result.learningStyle().name());
        dto.setKnowledgeReadiness(result.knowledgeReadiness().name());
        dto.setLearningFoundation(result.learningFoundation().name());
        dto.setRetentionStatus(result.retentionStatus().name());
        dto.setReasoningAbility(result.reasoningAbility().name());
        dto.setConfidenceLevel(result.profile().confidenceLevel().name());
        dto.setMotivationLevel(result.motivation().name());
        dto.setLearningMomentum(result.learningMomentum().name());
        dto.setLearningStability(result.learningStability().name());
        dto.setCognitiveLoad(result.cognitiveLoad().name());
        dto.setHeadline(result.teacherSummary().headline());
        dto.setHighlights(result.teacherSummary().highlights());
        dto.setTimestamp(result.timestamp());
        return dto;
    }
}
