package com.smart.tutor.reasoning.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Reasoning Analyze Request (Chapter 9B -- AI Reasoning Engine, Half 1).
 *
 * Body shape for {@code POST /api/v1/reasoning/analyze}. Only {@code
 * studentId} is required -- the controller looks up that student's most
 * recently built-or-served {@code DecisionContext} via {@code
 * DecisionContextService#latestContextForStudent}, matching this
 * chapter's "receives ONLY DecisionContext" input boundary (the request
 * itself never carries prediction/profile/memory data directly).
 */
public class ReasoningAnalyzeRequest {
    @NotNull
    private Long studentId;
    public ReasoningAnalyzeRequest() {}
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
}
