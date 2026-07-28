package com.smart.tutor.strategy.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Strategy Select Request (Chapter 9D -- Strategy Selection Engine).
 *
 * Body shape for {@code POST /api/v1/strategy/select}. Only {@code
 * studentId} is required -- mirrors {@code
 * LearningDiagnosisAnalyzeRequest} exactly: the controller looks up
 * that student's most recently built DecisionContext, runs it through
 * {@code ReasoningService#analyze} to obtain a fresh {@code
 * ReasoningResult}, hands that to {@code LearningDiagnosisService} for
 * a fresh {@code LearningDiagnosisResult}, and only then hands that
 * result to {@code StrategySelectionService#select} -- matching this
 * chapter's "receives ONLY LearningDiagnosis" input boundary at the
 * engine/service level, while still letting a caller kick off the
 * whole pipeline from nothing but a student id, the same one-call
 * ergonomics {@code POST /api/v1/diagnosis/analyze} already offers.
 * The request itself never carries a pre-built LearningDiagnosisResult,
 * ReasoningResult, or DecisionContext directly -- every selection is
 * produced from a fresh pass over the student's current state.
 */
public class StrategySelectRequest {

    @NotNull
    private Long studentId;

    public StrategySelectRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
}
