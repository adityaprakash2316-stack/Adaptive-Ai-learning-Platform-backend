package com.smart.tutor.dto;

import jakarta.validation.constraints.NotNull;

public class QuizGenerationRequest {

    @NotNull
    private Long studentId;

    @NotNull
    private Long conceptId;

    private Integer count = 5;

    // Optional: MCQ, CODING, SCENARIO, FILL_IN_BLANK. Null = mixed.
    private String type;

    public QuizGenerationRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
