package com.smart.tutor.diagnosis.dto;
import jakarta.validation.constraints.NotNull;
/**
 * Learning Diagnosis Analyze Request (Chapter 9C -- Learning Diagnosis Engine).
 *
 * Body shape for {@code POST /api/v1/diagnosis/analyze}. Only {@code
 * studentId} is required -- the controller (Chapter 9C, final wiring
 * pass) looks up that student's most recently built DecisionContext,
 * runs it through {@code ReasoningService#analyze} to obtain a fresh
 * {@code ReasoningResult}, and hands that to {@code
 * LearningDiagnosisService}, matching this chapter's "receives ONLY
 * ReasoningResult" input boundary (the request itself never carries
 * prediction/profile/memory data directly, and never carries a
 * pre-built ReasoningResult either -- every diagnosis is produced from
 * a fresh reasoning pass over the student's current DecisionContext).
 */
public class LearningDiagnosisAnalyzeRequest {
    @NotNull
    private Long studentId;
    public LearningDiagnosisAnalyzeRequest() {}
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
}
