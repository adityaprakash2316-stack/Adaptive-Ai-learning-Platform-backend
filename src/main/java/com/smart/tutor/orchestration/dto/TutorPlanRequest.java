package com.smart.tutor.orchestration.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Body shape for {@code POST /api/v1/tutor-plan}. Only {@code studentId} is
 * required, matching {@code ReasoningAnalyzeRequest}/{@code
 * StrategySelectRequest}'s own "just a student id" convention -- everything
 * else is looked up from that student's most recently built-or-served
 * {@code DecisionContext}.
 */
public class TutorPlanRequest {

    @NotNull
    private Long studentId;

    public TutorPlanRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
}
